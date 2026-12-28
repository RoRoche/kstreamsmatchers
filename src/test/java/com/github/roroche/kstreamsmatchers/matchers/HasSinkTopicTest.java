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
import org.apache.kafka.streams.Topology;
import org.apache.kafka.streams.processor.RecordContext;
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.IsNot;
import org.hamcrest.core.StringContains;
import org.hamcrest.core.StringEndsWith;
import org.junit.jupiter.api.Test;

/**
 * Structural checks for {@link HasSinkTopic}.
 *
 * @since 0.0.4
 */
@SuppressWarnings("allpublic")
final class HasSinkTopicTest {

    @Test
    void findsExplicitSink() {
        MatcherAssert.assertThat(
            "An explicit output topic should match",
            new OrdersTopology().value().describe(),
            new HasSinkTopic("validated-orders")
        );
    }

    @Test
    void findsIndependentSink() {
        MatcherAssert.assertThat(
            "Other subtopologies should contribute sinks",
            new OrdersTopology().value().describe(),
            new HasSinkTopic(new StringEndsWith("-log"))
        );
    }

    @Test
    void reportsMissingSink() {
        MatcherAssert.assertThat(
            "Source topics should not count as sinks",
            new Mismatch<>(
                new HasSinkTopic("orders"),
                new OrdersTopology().value().describe()
            ).toString(),
            new StringContains("validated-orders")
        );
    }

    @Test
    void rejectsDynamicDestination() {
        MatcherAssert.assertThat(
            "A dynamic sink should identify its node without running its extractor",
            new Mismatch<>(
                new HasSinkTopic("shipments"),
                new Topology().addSource("input", "orders").addSink(
                    "route",
                    (final String key, final String value, final RecordContext context) -> value,
                    "input"
                ).describe()
            ).toString(),
            new StringContains("dynamic sinks [route]")
        );
    }

    @Test
    void describesExplicitTopic() {
        MatcherAssert.assertThat(
            "Expectations should distinguish fixed topic names",
            new HasSinkTopic("abc").toString(),
            new StringContains("explicit sink topic \"abc\"")
        );
    }

    @Test
    void ignoresDynamicDestinations() {
        MatcherAssert.assertThat(
            "Even a constant extractor should not count as a static sink",
            new Topology().addSource("inbound", "orders").addSink(
                "route",
                (final String key, final String value, final RecordContext context) -> "fixed",
                "inbound"
            ).describe(),
            new IsNot<>(new HasSinkTopic("fixed"))
        );
    }
}
