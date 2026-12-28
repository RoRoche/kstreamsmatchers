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

import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.processor.api.Processor;
import org.apache.kafka.streams.processor.api.Record;
import org.apache.kafka.streams.state.Stores;
import org.cactoos.Scalar;

/**
 * Two independent local graphs and one global store with explicit node names.
 *
 * @since 0.0.4
 */
public final class OrdersTopology implements Scalar<Topology> {

    /**
     * Create an order topology for structural assertions.
     */
    public OrdersTopology() {
        // No configuration required.
    }

    @Override
    public Topology value() {
        final Topology topology = new Topology();
        topology.addSource("read-orders", "orders", "returns");
        topology.addProcessor("validate-order", OrdersTopology.Step::new, "read-orders");
        topology.addStateStore(
            Stores.keyValueStoreBuilder(
                Stores.inMemoryKeyValueStore("orders-store"), Serdes.String(), Serdes.String()
            ),
            "validate-order"
        );
        topology.addSink("write-orders", "validated-orders", "validate-order");
        topology.addSource("read-audit", "audit");
        topology.addProcessor("audit-order", OrdersTopology.Step::new, "read-audit");
        topology.addSink("write-audit", "audit-log", "audit-order");
        topology.addGlobalStore(
            Stores.keyValueStoreBuilder(
                Stores.inMemoryKeyValueStore("catalog"), Serdes.String(), Serdes.String()
            ).withLoggingDisabled(),
            "read-products", Serdes.String().deserializer(), Serdes.String().deserializer(),
            "products", "update-catalog", OrdersTopology.Step::new
        );
        return topology;
    }

    /**
     * Structural tests never execute a processor.
     *
     * @since 0.0.4
     */
    private record Step() implements Processor<String, String, Void, Void> {

        @Override
        public void process(final Record<String, String> input) {
            throw new UnsupportedOperationException("Structure test");
        }
    }
}
