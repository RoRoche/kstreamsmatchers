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

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.apache.kafka.streams.TopologyDescription;
import org.hamcrest.FeatureMatcher;
import org.hamcrest.Matcher;
import org.hamcrest.collection.IsMapContaining;
import org.hamcrest.core.IsEqual;
import org.hamcrest.core.IsIterableContaining;

/**
 * Match a directed edge between two node names. Paths through other nodes do not count.
 * <pre>{@code
 * MatcherAssert.assertThat(
 *     topology.describe(),
 *     new HasConnection("read-orders", "validate-order")
 * );
 * }</pre>
 *
 * @since 0.0.4
 */
// @checkstyle ProtectedMethodInFinalClassCheck (80 lines)
@SuppressWarnings("allpublic")
public final class HasConnection
    extends FeatureMatcher<TopologyDescription, Map<String, List<String>>> {

    /**
     * Match exact names.
     *
     * @param from Origin node name
     * @param target Direct successor name
     */
    public HasConnection(final String from, final String target) {
        this(new IsEqual<>(from), new IsEqual<>(target));
    }

    /**
     * Match both endpoints of the same directed edge.
     *
     * @param from Origin node matcher
     * @param target Direct successor matcher
     */
    public HasConnection(
        final Matcher<? super String> from,
        final Matcher<? super String> target
    ) {
        super(
            new IsMapContaining<String, List<String>>(
                from, new IsIterableContaining<String>(target)
            ),
            "direct successors",
            "direct successors"
        );
    }

    @Override
    protected Map<String, List<String>> featureValueOf(final TopologyDescription topology) {
        final Map<String, List<String>> links = new TreeMap<>();
        new TopologyNodes<>(topology, TopologyDescription.Node.class).value().forEach(
            (final TopologyDescription.Node node) -> links.put(
                node.name(),
                node.successors().stream().map(TopologyDescription.Node::name)
                    .sorted().toList()
            )
        );
        return links;
    }
}
