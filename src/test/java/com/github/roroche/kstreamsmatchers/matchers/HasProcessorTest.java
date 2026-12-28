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
import org.hamcrest.core.StringStartsWith;
import org.junit.jupiter.api.Test;

/**
 * Structural checks for {@link HasProcessor}.
 *
 * @since 0.0.4
 */
@SuppressWarnings("allpublic")
final class HasProcessorTest {

    @Test
    void findsProcessor() {
        MatcherAssert.assertThat(
            "Named processors should match",
            new OrdersTopology().value().describe(),
            new HasProcessor("validate-order")
        );
    }

    @Test
    void findsGlobalProcessor() {
        MatcherAssert.assertThat(
            "Global update processors should participate",
            new OrdersTopology().value().describe(),
            new HasProcessor(new StringStartsWith("update-"))
        );
    }

    @Test
    void excludesSourceNodes() {
        MatcherAssert.assertThat(
            "A source name should not count as a processor",
            new Mismatch<>(
                new HasProcessor("read-orders"),
                new OrdersTopology().value().describe()
            ).toString(),
            new AllOf<>(
                new StringContains("validate-order"),
                new StringContains("audit-order"),
                new IsNot<>(new StringContains("read-orders"))
            )
        );
    }
}
