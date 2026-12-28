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

import java.util.Optional;
import org.apache.kafka.streams.state.ReadOnlyKeyValueStore;
import org.hamcrest.Description;
import org.hamcrest.TypeSafeDiagnosingMatcher;

/**
 * Check key absence, e.g. {@code new StoreDoesNotContainKey<>("order-456")}.
 *
 * @param <K> Store key type
 * @since 0.0.4
 */
// @checkstyle ProtectedMethodInFinalClassCheck (100 lines)
@SuppressWarnings("allpublic")
public final class StoreDoesNotContainKey<K>
    extends TypeSafeDiagnosingMatcher<ReadOnlyKeyValueStore<K, ?>> {

    /**
     * Key to look up.
     */
    private final K key;

    /**
     * Look up one key.
     *
     * @param key Store key
     */
    public StoreDoesNotContainKey(final K key) {
        this.key = key;
    }

    @Override
    public void describeTo(final Description description) {
        description.appendText("store without key ").appendValue(this.key);
    }

    @Override
    protected boolean matchesSafely(
        final ReadOnlyKeyValueStore<K, ?> store, final Description description
    ) {
        final boolean matches = Optional.ofNullable(store.get(this.key)).isEmpty();
        if (!matches) {
            description.appendText("key ").appendValue(this.key).appendText(" was present");
        }
        return matches;
    }
}
