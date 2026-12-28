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

import org.apache.kafka.streams.state.KeyValueIterator;
import org.apache.kafka.streams.state.ReadOnlyKeyValueStore;
import org.hamcrest.FeatureMatcher;
import org.hamcrest.core.IsEqual;

/**
 * Count actual entries, e.g. {@code new StoreHasSize(2L)}. This scans the store.
 *
 * @since 0.0.5
 */
// @checkstyle ProtectedMethodInFinalClassCheck (100 lines)
@SuppressWarnings("allpublic")
public final class StoreHasSize
    extends FeatureMatcher<ReadOnlyKeyValueStore<?, ?>, Long> {

    /**
     * Match an exact count.
     *
     * @param size Number of entries
     */
    public StoreHasSize(final long size) {
        super(new IsEqual<>(size), "store size", "store size");
    }

    @Override
    @SuppressWarnings("allfinal")
    protected Long featureValueOf(final ReadOnlyKeyValueStore<?, ?> store) {
        long count = 0L;
        try (KeyValueIterator<?, ?> entries = store.all()) {
            while (entries.hasNext()) {
                entries.next();
                ++count;
            }
        }
        return count;
    }
}
