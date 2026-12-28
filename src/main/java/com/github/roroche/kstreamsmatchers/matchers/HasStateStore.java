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
import org.hamcrest.core.IsIterableContaining;

/**
 * Check the state stores declared by local and global processors.
 * <pre>{@code
 * MatcherAssert.assertThat(topology.describe(), new HasStateStore("orders-store"));
 * }</pre>
 *
 * @since 0.0.4
 */
// @checkstyle ProtectedMethodInFinalClassCheck (100 lines)
@SuppressWarnings("allpublic")
public final class HasStateStore
    extends FeatureMatcher<TopologyDescription, Iterable<String>> {

    /**
     * Match an exact state store.
     *
     * @param expected Expected state store
     */
    public HasStateStore(final String expected) {
        this(new IsEqual<>(expected));
    }

    /**
     * Match a state store by name.
     *
     * @param expected Name matcher
     */
    public HasStateStore(final Matcher<? super String> expected) {
        super(
            new IsIterableContaining<>(expected), "state store", "declared state stores"
        );
    }

    @Override
    protected Iterable<String> featureValueOf(final TopologyDescription topology) {
        return new TopologyNodes<>(topology, TopologyDescription.Processor.class).value().flatMap(
            (final TopologyDescription.Processor node) -> node.stores().stream()
        ).distinct().sorted().toList();
    }
}
