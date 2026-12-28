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
package com.github.roroche.kstreamsmatchers.topology;

import java.time.Duration;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.apache.kafka.streams.state.Stores;
import org.cactoos.Scalar;

/**
 * Count events in a real Kafka window store.
 *
 * @since 0.0.4
 */
public final class WindowStoreTopology implements Scalar<Topology> {

    /**
     * Create an independent topology per test.
     */
    public WindowStoreTopology() {
        // No configuration required.
    }

    @Override
    public Topology value() {
        final StreamsBuilder builder = new StreamsBuilder();
        builder.<String, String>stream("events").groupByKey().windowedBy(
            TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(1L))
        ).count(
            Materialized.<String, Long>as(
                Stores.inMemoryWindowStore(
                    "counts", Duration.ofMinutes(1L), Duration.ofSeconds(1L), false
                )
            ).withKeySerde(Serdes.String()).withValueSerde(Serdes.Long())
        );
        return builder.build();
    }
}
