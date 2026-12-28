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
 * Structural checks for {@link HasProcessorConnectedToStore}.
 *
 * @since 0.0.4
 */
@SuppressWarnings("allpublic")
final class HasProcessorConnectedToStoreTest {

    @Test
    void findsStoreBinding() {
        MatcherAssert.assertThat(
            "Only a processor with a store reference should match",
            new OrdersTopology().value().describe(),
            new HasProcessorConnectedToStore("validate-order", "orders-store")
        );
    }

    @Test
    void matchesGlobalBinding() {
        MatcherAssert.assertThat(
            "Global store ownership should be explicit",
            new OrdersTopology().value().describe(),
            new HasProcessorConnectedToStore(
                new StringStartsWith("update-"), new StringEndsWith("log")
            )
        );
    }

    @Test
    void reportsMissingBinding() {
        MatcherAssert.assertThat(
            "A store owned by another processor should fail",
            new Mismatch<>(
                new HasProcessorConnectedToStore("audit-order", "orders-store"),
                new OrdersTopology().value().describe()
            ).toString(),
            new AllOf<>(
                new StringContains("processor stores"),
                new StringContains("audit-order"),
                new StringContains("orders-store")
            )
        );
    }

    @Test
    void rejectsImplicitAccess() {
        MatcherAssert.assertThat(
            "Global availability should not imply a declared connection",
            new OrdersTopology().value().describe(),
            new IsNot<>(new HasProcessorConnectedToStore("validate-order", "catalog"))
        );
    }

    @Test
    void rejectsMissingProcessor() {
        MatcherAssert.assertThat(
            "An existing store cannot compensate for a missing processor",
            new OrdersTopology().value().describe(),
            new IsNot<>(new HasProcessorConnectedToStore("absent", "orders-store"))
        );
    }
}
