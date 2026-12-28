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
import java.util.Optional;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.kstream.Windowed;
import org.apache.kafka.streams.state.KeyValueIterator;
import org.apache.kafka.streams.state.ReadOnlySessionStore;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeDiagnosingMatcher;
import org.hamcrest.core.AllOf;

/**
 * Match one session in any order. Start and end are epoch milliseconds.
 * <pre>{@code
 * new SessionStoreContains<>(
 *     new KeyValueMatches<>(new IsEqual<>("order-123"), new IsValidatedOrder()),
 *     new IsEqual<>(1000L), new IsEqual<>(1500L)
 * )
 * }</pre>
 *
 * @param <K> Store key type
 * @param <V> Aggregate type
 * @since 0.0.4
 */
// @checkstyle ProtectedMethodInFinalClassCheck (100 lines)
@SuppressWarnings("allpublic")
public final class SessionStoreContains<K, V>
    extends TypeSafeDiagnosingMatcher<ReadOnlySessionStore<K, V>> {

    /**
     * Entry and start expectations.
     */
    private final Matcher<KafkaRecord<K, V>> expected;

    /**
     * Session end expectation.
     */
    private final Matcher<? super Long> end;

    /**
     * Check the aggregate and both bounds on the same entry.
     *
     * @param expected Record expectation
     * @param start Session start matcher
     * @param end Session end matcher
     */
    public SessionStoreContains(
        final Matcher<? super KafkaRecord<K, V>> expected,
        final Matcher<? super Long> start,
        final Matcher<? super Long> end
    ) {
        this.expected = new AllOf<>(expected, new HasTimestamp(start));
        this.end = end;
    }

    @Override
    public void describeTo(final Description description) {
        description.appendText("session matching ").appendDescriptionOf(this.expected)
            .appendText(" ending at ").appendDescriptionOf(this.end);
    }

    // Kafka defines two null keys as the unbounded range for fetch.
    @Override
    @SuppressWarnings({"nullfree", "allfinal"})
    protected boolean matchesSafely(
        final ReadOnlySessionStore<K, V> store, final Description description
    ) {
        final StoreMismatches failures = new StoreMismatches();
        boolean found = false;
        try (KeyValueIterator<Windowed<K>, V> entries = store.fetch(null, null)) {
            if (!entries.hasNext()) {
                description.appendText("session store was empty");
            }
            while (!found && entries.hasNext()) {
                final KeyValue<Windowed<K>, V> entry = entries.next();
                final KafkaRecord<K, V> candidate = new KafkaRecord<>(
                    new RecordHeaders(), entry.key.key(), entry.value,
                    Optional.of(entry.key.window().start())
                );
                final long finish = entry.key.window().end();
                final boolean matches = this.expected.matches(candidate);
                found = matches && this.end.matches(finish);
                if (!found && !(description instanceof Description.NullDescription)) {
                    failures.add(
                        (final Description detail) -> {
                            detail.appendText("session ").appendValue(entry.key.key()).appendText(
                                String.format(" [%d, %d]: ", entry.key.window().start(), finish)
                            );
                            if (matches) {
                                detail.appendText("session end ");
                                this.end.describeMismatch(finish, detail);
                            } else {
                                this.expected.describeMismatch(candidate, detail);
                            }
                        }
                    );
                }
            }
        }
        description.appendDescriptionOf(failures);
        return found;
    }
}
