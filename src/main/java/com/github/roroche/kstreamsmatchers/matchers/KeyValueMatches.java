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
import com.github.roroche.kstreamsmatchers.WithKey;
import com.github.roroche.kstreamsmatchers.WithValue;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.hamcrest.core.AllOf;

/**
 * Match a key and a domain value on the same record.
 * <pre>{@code
 * new OutputTopicContains<>(new KeyValueMatches<>(
 *     new IsEqual<>("order-123"), new IsValidatedOrder()
 * ))
 * }</pre>
 *
 * @param <K> Key type
 * @param <V> Value type
 * @since 0.0.4
 */
// @checkstyle ProtectedMethodInFinalClassCheck (60 lines)
@SuppressWarnings("allpublic")
public final class KeyValueMatches<K, V> extends TypeSafeMatcher<KafkaRecord<K, V>> {

    /**
     * Key expectation.
     */
    private final Matcher<WithKey<K>> keys;

    /**
     * Business expectation.
     */
    private final Matcher<WithValue<V>> values;

    /**
     * Match both parts.
     *
     * @param key Key expectation
     * @param value Domain expectation
     */
    public KeyValueMatches(final Matcher<? super K> key, final Matcher<? super V> value) {
        this.keys = new HasKey<>(key);
        this.values = new HasValue<>(value);
    }

    @Override
    public void describeTo(final Description description) {
        new AllOf<KafkaRecord<K, V>>(this.keys, this.values).describeTo(description);
    }

    @Override
    protected boolean matchesSafely(final KafkaRecord<K, V> actual) {
        return this.keys.matches(actual) && this.values.matches(actual);
    }

    @Override
    protected void describeMismatchSafely(
        final KafkaRecord<K, V> actual, final Description description
    ) {
        if (this.keys.matches(actual)) {
            description.appendText("key matched; ");
            this.values.describeMismatch(actual, description);
        } else {
            this.keys.describeMismatch(actual, description);
        }
    }
}
