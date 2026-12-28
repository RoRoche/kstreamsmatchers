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

import com.github.roroche.kstreamsmatchers.topology.OrdersTopology;
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.AllOf;
import org.hamcrest.core.IsNot;
import org.hamcrest.core.StringContains;
import org.hamcrest.core.StringEndsWith;
import org.hamcrest.core.StringStartsWith;
import org.junit.jupiter.api.Test;

/**
 * Structural checks for {@link HasConnection}.
 *
 * @since 0.0.4
 */
@SuppressWarnings("allpublic")
final class HasConnectionTest {

    @Test
    void matchesDirectEdge() {
        MatcherAssert.assertThat(
            "A source connects to its immediate processor",
            new OrdersTopology().value().describe(),
            new HasConnection("read-orders", "validate-order")
        );
    }

    @Test
    void matchesGlobalEdge() {
        MatcherAssert.assertThat(
            "The global source connects to the update processor",
            new OrdersTopology().value().describe(),
            new HasConnection("read-products", "update-catalog")
        );
    }

    @Test
    void acceptsNameMatchers() {
        MatcherAssert.assertThat(
            "Both endpoints may use custom matchers",
            new OrdersTopology().value().describe(),
            new HasConnection(new StringStartsWith("audit-"), new StringEndsWith("-audit"))
        );
    }

    @Test
    void rejectsTransitiveEdge() {
        MatcherAssert.assertThat(
            "A two-hop path is not a direct edge",
            new Mismatch<>(
                new HasConnection("read-orders", "write-orders"),
                new OrdersTopology().value().describe()
            ).toString(),
            new AllOf<>(
                new StringContains("direct successors"),
                new StringContains("read-orders"),
                new StringContains("validate-order")
            )
        );
    }

    @Test
    void rejectsReverseEdge() {
        MatcherAssert.assertThat(
            "Connections have a direction",
            new OrdersTopology().value().describe(),
            new IsNot<>(new HasConnection("write-orders", "validate-order"))
        );
    }

    @Test
    void rejectsUnrelatedNodes() {
        MatcherAssert.assertThat(
            "Nodes in separate graphs should never connect",
            new OrdersTopology().value().describe(),
            new IsNot<>(new HasConnection("read-orders", "audit-order"))
        );
    }
}
