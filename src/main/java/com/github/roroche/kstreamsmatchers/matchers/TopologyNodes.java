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

import java.util.stream.Stream;
import org.apache.kafka.streams.TopologyDescription;
import org.cactoos.Scalar;

/**
 * Nodes of one public Kafka type across local graphs and global stores.
 *
 * @param <T> Node type
 * @since 0.0.4
 */
final class TopologyNodes<T extends TopologyDescription.Node> implements Scalar<Stream<T>> {

    /**
     * Structural description.
     */
    private final TopologyDescription topology;

    /**
     * Requested node role.
     */
    private final Class<T> role;

    /**
     * Select nodes by their public interface.
     *
     * @param topology Described topology
     * @param role Node interface
     */
    TopologyNodes(final TopologyDescription topology, final Class<T> role) {
        this.topology = topology;
        this.role = role;
    }

    @Override
    public Stream<T> value() {
        return Stream.concat(
            this.topology.subtopologies().stream().flatMap(
                (final TopologyDescription.Subtopology graph) -> graph.nodes().stream()
            ),
            this.topology.globalStores().stream().flatMap(
                (final TopologyDescription.GlobalStore store) -> Stream.of(
                    store.source(), store.processor()
                )
            )
        ).filter(this.role::isInstance).map(this.role::cast);
    }
}
