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
import java.util.ArrayList;
import java.util.List;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.state.KeyValueIterator;
import org.apache.kafka.streams.state.ReadOnlyKeyValueStore;
import org.hamcrest.FeatureMatcher;
import org.hamcrest.Matcher;
import org.hamcrest.core.IsIterableContaining;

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
    extends FeatureMatcher<ReadOnlyKeyValueStore<K, V>, Iterable<KafkaRecord<K, V>>> {

    /**
     * Match one entry.
     *
     * @param expected Record expectation
     */
    public StoreContains(final Matcher<? super KafkaRecord<K, V>> expected) {
        super(new IsIterableContaining<>(expected), "store with", "entries");
    }

    @Override
    protected Iterable<KafkaRecord<K, V>> featureValueOf(
        final ReadOnlyKeyValueStore<K, V> store
    ) {
        final List<KafkaRecord<K, V>> records = new ArrayList<>(0);
        final KeyValueIterator<K, V> entries = store.all();
        try (entries) {
            while (entries.hasNext()) {
                final KeyValue<K, V> entry = entries.next();
                records.add(new KafkaRecord<>(new RecordHeaders(), entry.key, entry.value));
            }
        }
        return records;
    }
}
