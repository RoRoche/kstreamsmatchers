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
 * Check an explicit store reference. Global visibility alone does not imply a reference.
 * <pre>{@code
 * MatcherAssert.assertThat(
 *     topology.describe(),
 *     new HasProcessorConnectedToStore("validate-order", "orders-store")
 * );
 * }</pre>
 *
 * @since 0.0.4
 */
// @checkstyle ProtectedMethodInFinalClassCheck (80 lines)
@SuppressWarnings("allpublic")
public final class HasProcessorConnectedToStore
    extends FeatureMatcher<TopologyDescription, Map<String, List<String>>> {

    /**
     * Match exact names.
     *
     * @param processor Processor name
     * @param store State store name
     */
    public HasProcessorConnectedToStore(final String processor, final String store) {
        this(new IsEqual<>(processor), new IsEqual<>(store));
    }

    /**
     * Require both names to match the same relationship.
     *
     * @param processor Processor matcher
     * @param store State store matcher
     */
    public HasProcessorConnectedToStore(
        final Matcher<? super String> processor,
        final Matcher<? super String> store
    ) {
        super(
            new IsMapContaining<String, List<String>>(
                processor, new IsIterableContaining<String>(store)
            ),
            "processor stores",
            "processor stores"
        );
    }

    @Override
    protected Map<String, List<String>> featureValueOf(final TopologyDescription topology) {
        final Map<String, List<String>> links = new TreeMap<>();
        new TopologyNodes<>(topology, TopologyDescription.Processor.class).value().forEach(
            (final TopologyDescription.Processor node) -> links.put(
                node.name(),
                node.stores().stream().sorted().toList()
            )
        );
        return links;
    }
}
