/*
 * MIT License
 *
 * Copyright (c) 2026 Romain Rochegude
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package com.github.roroche.kstreamsmatchers.matchers;

import com.github.roroche.kstreamsmatchers.KafkaRecord;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.state.KeyValueIterator;
import org.apache.kafka.streams.state.ReadOnlyKeyValueStore;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeDiagnosingMatcher;

/**
 * Match any entry, ignoring order and allowing other entries.
 * <pre>{@code
 * new StoreContains<>(new KeyValueMatches<>(
 *     new IsEqual<>("order-123"), new IsValidatedOrder()
 * ))
 * }</pre>
 *
 * @param <K> Store key type
 * @param <V> Store value type
 * @since 0.0.4
 */
// @checkstyle ProtectedMethodInFinalClassCheck (100 lines)
@SuppressWarnings("allpublic")
public final class StoreContains<K, V>
    extends TypeSafeDiagnosingMatcher<ReadOnlyKeyValueStore<K, V>> {

    /**
     * Entry expectation.
     */
    private final Matcher<? super KafkaRecord<K, V>> expected;

    /**
     * Match one entry.
     *
     * @param expected Record expectation
     */
    public StoreContains(final Matcher<? super KafkaRecord<K, V>> expected) {
        this.expected = expected;
    }

    @Override
    public void describeTo(final Description description) {
        description.appendText("store with entry ").appendDescriptionOf(this.expected);
    }

    @Override
    @SuppressWarnings("allfinal")
    protected boolean matchesSafely(
        final ReadOnlyKeyValueStore<K, V> store, final Description description
    ) {
        final StoreMismatches failures = new StoreMismatches();
        boolean found = false;
        try (KeyValueIterator<K, V> entries = store.all()) {
            if (!entries.hasNext()) {
                description.appendText("store was empty");
            }
            while (!found && entries.hasNext()) {
                final KeyValue<K, V> entry = entries.next();
                final KafkaRecord<K, V> candidate = new KafkaRecord<>(
                    new RecordHeaders(), entry.key, entry.value
                );
                found = this.expected.matches(candidate);
                if (!found && !(description instanceof Description.NullDescription)) {
                    failures.add(
                        (final Description detail) -> {
                            detail.appendText("entry with key ").appendValue(entry.key)
                                .appendText(": ");
                            this.expected.describeMismatch(candidate, detail);
                        }
                    );
                }
            }
        }
        description.appendDescriptionOf(failures);
        return found;
    }
}
