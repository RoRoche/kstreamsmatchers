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

import org.apache.kafka.streams.TopologyDescription;
import org.cactoos.list.ListOf;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.hamcrest.core.AllOf;

/**
 * Combine structural assertions as Architecture as Code.
 * Name important processors and stores in the topology, then check those names
 * and their relationships without starting a broker or running the topology.
 * Hamcrest reports the first failed expectation in declaration order.
 * <pre>{@code
 * MatcherAssert.assertThat(
 *     topology.describe(),
 *     new TopologyContains(
 *         new HasSourceTopic("orders"),
 *         new HasSinkTopic("validated-orders"),
 *         new HasStateStore("orders-store"),
 *         new HasProcessorConnectedToStore("validate-order", "orders-store")
 *     )
 * );
 * }</pre>
 *
 * @since 0.0.4
 */
// @checkstyle ProtectedMethodInFinalClassCheck (60 lines)
@SuppressWarnings("allpublic")
public final class TopologyContains extends TypeSafeMatcher<TopologyDescription> {

    /**
     * All structural expectations.
     */
    private final Matcher<TopologyDescription> combined;

    /**
     * Compose built-in and custom Hamcrest matchers.
     *
     * @param expected Structural expectations
     */
    @SafeVarargs
    public TopologyContains(final Matcher<? super TopologyDescription>... expected) {
        this.combined = new AllOf<TopologyDescription>(new ListOf<>(expected));
    }

    @Override
    public void describeTo(final Description description) {
        this.combined.describeTo(description);
    }

    @Override
    protected boolean matchesSafely(final TopologyDescription topology) {
        return this.combined.matches(topology);
    }

    @Override
    protected void describeMismatchSafely(
        final TopologyDescription topology, final Description description
    ) {
        this.combined.describeMismatch(topology, description);
    }
}
