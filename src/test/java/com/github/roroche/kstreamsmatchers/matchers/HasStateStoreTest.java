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
import org.hamcrest.core.StringContains;
import org.hamcrest.core.StringStartsWith;
import org.junit.jupiter.api.Test;

/**
 * Structural checks for {@link HasStateStore}.
 *
 * @since 0.0.4
 */
@SuppressWarnings("allpublic")
final class HasStateStoreTest {

    @Test
    void findsLocalStore() {
        MatcherAssert.assertThat(
            "A processor should reference its local store",
            new OrdersTopology().value().describe(),
            new HasStateStore("orders-store")
        );
    }

    @Test
    void findsGlobalStore() {
        MatcherAssert.assertThat(
            "The global processor should reference its store",
            new OrdersTopology().value().describe(),
            new HasStateStore(new StringStartsWith("cat"))
        );
    }

    @Test
    void reportsActualStores() {
        MatcherAssert.assertThat(
            "A missing store should identify the existing stores",
            new Mismatch<>(
                new HasStateStore("orders"),
                new OrdersTopology().value().describe()
            ).toString(),
            new AllOf<>(
                new StringContains("catalog"), new StringContains("orders-store")
            )
        );
    }
}
