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
import java.time.Instant;
import java.util.Optional;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.Windowed;
import org.apache.kafka.streams.state.KeyValueIterator;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeDiagnosingMatcher;

/**
 * Match any entry whose window starts within the inclusive range.
 * Use {@link HasTimestamp} for the window start in epoch milliseconds.
 * <pre>{@code
 * new WindowStoreContains<>(from, until, new AllOf<KafkaRecord<String, Long>>(
 *     new HasKey<>("order-123"), new HasTimestamp(new IsEqual<>(1000L))
 * ))
 * }</pre>
 *
 * @param <K> Store key type
 * @param <V> Store value type
 * @since 0.0.4
 */
// @checkstyle ProtectedMethodInFinalClassCheck (100 lines)
@SuppressWarnings("allpublic")
public final class WindowStoreContains<K, V>
    extends TypeSafeDiagnosingMatcher<ReadOnlyWindowStore<K, V>> {

    /**
     * Entry expectation.
     */
    private final Matcher<? super KafkaRecord<K, V>> expected;

    /**
     * Earliest window start.
     */
    private final Instant from;

    /**
     * Latest window start.
     */
    private final Instant until;

    /**
     * Match one window, regardless of iteration order.
     *
     * @param from Inclusive lower bound
     * @param until Inclusive upper bound
     * @param expected Record expectation
     */
    public WindowStoreContains(
        final Instant from,
        final Instant until,
        final Matcher<? super KafkaRecord<K, V>> expected
    ) {
        this.expected = expected;
        this.from = from;
        this.until = until;
    }

    @Override
    public void describeTo(final Description description) {
        description.appendText("window starting in [").appendValue(this.from)
            .appendText(", ").appendValue(this.until).appendText("] matching ")
            .appendDescriptionOf(this.expected);
    }

    @Override
    @SuppressWarnings("allfinal")
    protected boolean matchesSafely(
        final ReadOnlyWindowStore<K, V> store, final Description description
    ) {
        final StoreMismatches failures = new StoreMismatches();
        boolean found = false;
        try (
            KeyValueIterator<Windowed<K>, V> entries = store.fetchAll(this.from, this.until)
        ) {
            if (!entries.hasNext()) {
                description.appendText(
                    String.format(
                        "no windows in range [%d, %d]",
                        this.from.toEpochMilli(), this.until.toEpochMilli()
                    )
                );
            }
            while (!found && entries.hasNext()) {
                final KeyValue<Windowed<K>, V> entry = entries.next();
                final KafkaRecord<K, V> candidate = new KafkaRecord<>(
                    new RecordHeaders(), entry.key.key(), entry.value,
                    Optional.of(entry.key.window().start())
                );
                found = this.expected.matches(candidate);
                if (!found && !(description instanceof Description.NullDescription)) {
                    failures.add(
                        (final Description detail) -> {
                            detail.appendText("window ").appendValue(entry.key.key())
                                .appendText(" starting at ").appendValue(entry.key.window().start())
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
