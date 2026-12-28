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
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.IsEqual;
import org.hamcrest.core.IsNot;
import org.hamcrest.core.StringContains;
import org.junit.jupiter.api.Test;

/**
 * Structural checks for {@link HasSubtopologyCount}.
 *
 * @since 0.0.4
 */
@SuppressWarnings("allpublic")
final class HasSubtopologyCountTest {

    @Test
    void countsIndependentGraphs() {
        MatcherAssert.assertThat(
            "Global stores should not increase the count",
            new OrdersTopology().value().describe(),
            new HasSubtopologyCount(2)
        );
    }

    @Test
    void matchesCustomCount() {
        MatcherAssert.assertThat(
            "Count matchers should work independently",
            new OrdersTopology().value().describe(),
            new HasSubtopologyCount(new IsNot<>(new IsEqual<>(1)))
        );
    }

    @Test
    void reportsActualCount() {
        MatcherAssert.assertThat(
            "The diagnostic should give the local count",
            new Mismatch<>(
                new HasSubtopologyCount(3),
                new OrdersTopology().value().describe()
            ).toString(),
            new StringContains("subtopology count was <2>")
        );
    }

    @Test
    void countsEmptyTopology() {
        MatcherAssert.assertThat(
            "An empty topology has no local graphs",
            new Topology().describe(),
            new HasSubtopologyCount(0)
        );
    }
}
