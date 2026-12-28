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

import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import org.apache.kafka.streams.TopologyDescription;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeDiagnosingMatcher;
import org.hamcrest.core.IsEqual;

/**
 * Check explicit source topics. Patterns do not declare a specific topic.
 * <pre>{@code
 * MatcherAssert.assertThat(topology.describe(), new HasSourceTopic("orders"));
 * }</pre>
 *
 * @since 0.0.4
 */
// @checkstyle ProtectedMethodInFinalClassCheck (100 lines)
@SuppressWarnings("allpublic")
public final class HasSourceTopic
    extends TypeSafeDiagnosingMatcher<TopologyDescription> {

    /**
     * Name expectation.
     */
    private final Matcher<? super String> expected;

    /**
     * Match an exact source topic.
     *
     * @param expected Expected source topic
     */
    public HasSourceTopic(final String expected) {
        this(new IsEqual<>(expected));
    }

    /**
     * Match a source topic by name.
     *
     * @param expected Name matcher
     */
    public HasSourceTopic(final Matcher<? super String> expected) {
        this.expected = expected;
    }

    @Override
    public void describeTo(final Description description) {
        description.appendText("explicit source topic ").appendDescriptionOf(this.expected);
    }

    @Override
    protected boolean matchesSafely(
        final TopologyDescription topology, final Description description
    ) {
        final Set<String> names = new TreeSet<>();
        final Set<String> excluded = new TreeSet<>();
        new TopologyNodes<>(topology, TopologyDescription.Source.class).value().forEach(
            (final TopologyDescription.Source node) -> {
                Optional.ofNullable(node.topicSet()).ifPresent(names::addAll);
                Optional.ofNullable(node.topicPattern()).ifPresent(
                    (final Pattern pattern) -> excluded.add(pattern.pattern())
                );
            }
        );
        final boolean matches = names.stream().anyMatch(this.expected::matches);
        if (!matches) {
            description.appendText("explicit source topics ").appendValueList("[", ", ", "]", names)
                .appendText("; source patterns [").appendText(String.join(", ", excluded))
                .appendText("]");
        }
        return matches;
    }
}
