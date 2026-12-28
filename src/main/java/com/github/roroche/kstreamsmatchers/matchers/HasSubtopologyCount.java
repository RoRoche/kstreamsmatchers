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
import org.hamcrest.FeatureMatcher;
import org.hamcrest.Matcher;
import org.hamcrest.core.IsEqual;

/**
 * Count local subtopologies. Kafka describes global stores separately.
 * <pre>{@code
 * MatcherAssert.assertThat(topology.describe(), new HasSubtopologyCount(2));
 * }</pre>
 *
 * @since 0.0.4
 */
// @checkstyle ProtectedMethodInFinalClassCheck (50 lines)
@SuppressWarnings("allpublic")
public final class HasSubtopologyCount extends FeatureMatcher<TopologyDescription, Integer> {

    /**
     * Match an exact count.
     *
     * @param expected Number of local subtopologies
     */
    public HasSubtopologyCount(final int expected) {
        this(new IsEqual<>(expected));
    }

    /**
     * Match a structural constraint on the count.
     *
     * @param expected Count matcher
     */
    public HasSubtopologyCount(final Matcher<? super Integer> expected) {
        super(expected, "subtopology count", "subtopology count");
    }

    @Override
    protected Integer featureValueOf(final TopologyDescription topology) {
        return topology.subtopologies().size();
    }
}
