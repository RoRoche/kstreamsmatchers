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
import com.github.roroche.kstreamsmatchers.topology.WordCountTopology;
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.AllOf;
import org.hamcrest.core.IsNot;
import org.hamcrest.core.StringContains;
import org.junit.jupiter.api.Test;

/**
 * Structural checks for {@link TopologyContains}.
 *
 * @since 0.0.4
 */
@SuppressWarnings("allpublic")
final class TopologyContainsTest {

    @Test
    void checksArchitecture() {
        MatcherAssert.assertThat(
            "The order topology should retain all shared contracts",
            new OrdersTopology().value().describe(),
            new TopologyContains(
                new HasSourceTopic("orders"),
                new HasSinkTopic("validated-orders"),
                new HasStateStore("orders-store")
            )
        );
    }

    @Test
    void composesWithHamcrest() {
        MatcherAssert.assertThat(
            "Standard Hamcrest expectations should work inside and outside",
            new OrdersTopology().value().describe(),
            new AllOf<>(
                new TopologyContains(
                    new IsNot<>(new HasConnection("read-orders", "write-orders")),
                    new HasSubtopologyCount(2)
                ),
                new HasProcessorConnectedToStore("validate-order", "orders-store")
            )
        );
    }

    @Test
    void reportsFailedRule() {
        MatcherAssert.assertThat(
            "The failing rule and the actual sinks should appear together",
            new Mismatch<>(
                new TopologyContains(
                    new HasSourceTopic("orders"), new HasSinkTopic("absent")
                ),
                new OrdersTopology().value().describe()
            ).toString(),
            new AllOf<>(
                new StringContains("absent"),
                new StringContains("validated-orders")
            )
        );
    }

    @Test
    void describesEveryRule() {
        MatcherAssert.assertThat(
            "Descriptions should include each architectural expectation",
            new TopologyContains(
                new HasSourceTopic("orders"), new HasProcessor("validate-order")
            ).toString(),
            new AllOf<>(
                new StringContains("orders"), new StringContains("validate-order")
            )
        );
    }

    @Test
    void checksDslTopology() {
        MatcherAssert.assertThat(
            "The Streams DSL should expose named resources without a broker",
            new WordCountTopology().value().describe(),
            new TopologyContains(
                new HasSourceTopic("input-topic"),
                new HasStateStore("counts-store"),
                new HasSinkTopic("output-topic")
            )
        );
    }

    @Test
    void rejectsPartialMatch() {
        MatcherAssert.assertThat(
            "The composition must fail when one rule breaks",
            new OrdersTopology().value().describe(),
            new IsNot<>(
                new TopologyContains(
                    new HasSourceTopic("orders"), new HasStateStore("missing")
                )
            )
        );
    }
}
