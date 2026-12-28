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
import java.util.regex.Pattern;
import org.apache.kafka.streams.Topology;
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.IsNot;
import org.hamcrest.core.StringContains;
import org.hamcrest.core.StringStartsWith;
import org.junit.jupiter.api.Test;

/**
 * Structural checks for {@link HasSourceTopic}.
 *
 * @since 0.0.4
 */
@SuppressWarnings("allpublic")
final class HasSourceTopicTest {

    @Test
    void findsSecondDeclaredTopic() {
        MatcherAssert.assertThat(
            "Every topic of a multi-topic source should match",
            new OrdersTopology().value().describe(),
            new HasSourceTopic("returns")
        );
    }

    @Test
    void findsGlobalSource() {
        MatcherAssert.assertThat(
            "Global input topics should participate",
            new OrdersTopology().value().describe(),
            new HasSourceTopic(new StringStartsWith("prod"))
        );
    }

    @Test
    void listsDeclaredNames() {
        MatcherAssert.assertThat(
            "Missing sources should list sorted names",
            new Mismatch<>(
                new HasSourceTopic("unknown"),
                new OrdersTopology().value().describe()
            ).toString(),
            new StringContains("audit")
        );
    }

    @Test
    void rejectsPatternAsLiteral() {
        MatcherAssert.assertThat(
            "A pattern cannot guarantee a particular topic",
            new Mismatch<>(
                new HasSourceTopic("orders"),
                new Topology().addSource("pattern", Pattern.compile("ord.*")).describe()
            ).toString(),
            new StringContains("ord.*")
        );
    }

    @Test
    void describesExplicitTopic() {
        MatcherAssert.assertThat(
            "Expectations should distinguish fixed topic names",
            new HasSourceTopic("abc").toString(),
            new StringContains("explicit source topic \"abc\"")
        );
    }

    @Test
    void ignoresMatchingPatterns() {
        MatcherAssert.assertThat(
            "A pattern should never count as a declared topic",
            new Topology().addSource("pattern", Pattern.compile("ord.*")).describe(),
            new IsNot<>(new HasSourceTopic("orders"))
        );
    }
}
