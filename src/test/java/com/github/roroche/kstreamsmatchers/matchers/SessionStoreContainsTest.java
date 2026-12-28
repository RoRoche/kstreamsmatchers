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

import com.github.roroche.kstreamsmatchers.configuration.PassThroughConfiguration;
import com.github.roroche.kstreamsmatchers.extensions.TopologyTest;
import com.github.roroche.kstreamsmatchers.extensions.WithTopologyTestDriver;
import com.github.roroche.kstreamsmatchers.topology.SessionStoreTopology;
import java.time.Instant;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.TopologyTestDriver;
import org.apache.kafka.streams.state.SessionStore;
import org.cactoos.Scalar;
import org.hamcrest.Description;
import org.hamcrest.MatcherAssert;
import org.hamcrest.StringDescription;
import org.hamcrest.core.IsEqual;
import org.hamcrest.core.IsNot;
import org.hamcrest.core.StringContains;
import org.hamcrest.core.StringStartsWith;
import org.junit.jupiter.api.Test;

/**
 * Assertions against real Kafka state stores.
 *
 * @since 0.0.4
 */
@SuppressWarnings("allpublic")
@TopologyTest(
    configuration = PassThroughConfiguration.class,
    topology = SessionStoreTopology.class
)
final class SessionStoreContainsTest {

    @Test
    void matchesMergedSession(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "The first session should include two events",
            new SessionStoreContainsTest.Events(driver).value(),
            new SessionStoreContains<>(
                new KeyValueMatches<>(new StringStartsWith("order"), new IsEqual<>(2L)),
                new IsEqual<>(1000L),
                new IsEqual<>(1500L)
            )
        );
    }

    @Test
    void matchesSingleEvent(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "A single event should start and end at the same instant",
            new SessionStoreContainsTest.Events(driver).value(),
            new SessionStoreContains<>(
                new KeyValueMatches<>(new StringStartsWith("order"), new IsEqual<>(1L)),
                new IsEqual<>(3000L),
                new IsEqual<>(3000L)
            )
        );
    }

    @Test
    void rejectsDifferentKey(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "A different key should fail",
            new SessionStoreContainsTest.Events(driver).value(),
            new IsNot<>(
                new SessionStoreContains<>(
                    new KeyValueMatches<>(new StringStartsWith("other"), new IsEqual<>(2L)),
                    new IsEqual<>(1000L),
                    new IsEqual<>(1500L)
                )
            )
        );
    }

    @Test
    void rejectsDifferentValue(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "A wrong count should fail",
            new SessionStoreContainsTest.Events(driver).value(),
            new IsNot<>(
                new SessionStoreContains<>(
                    new KeyValueMatches<>(new StringStartsWith("order"), new IsEqual<>(3L)),
                    new IsEqual<>(1000L),
                    new IsEqual<>(1500L)
                )
            )
        );
    }

    @Test
    void rejectsDifferentStart(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "A wrong start should fail",
            new SessionStoreContainsTest.Events(driver).value(),
            new IsNot<>(
                new SessionStoreContains<>(
                    new KeyValueMatches<>(new StringStartsWith("order"), new IsEqual<>(2L)),
                    new IsEqual<>(999L),
                    new IsEqual<>(1500L)
                )
            )
        );
    }

    @Test
    void rejectsMixedSessions(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "Both bounds must belong to one session",
            new SessionStoreContainsTest.Events(driver).value(),
            new IsNot<>(
                new SessionStoreContains<>(
                    new KeyValueMatches<>(new StringStartsWith("order"), new IsEqual<>(2L)),
                    new IsEqual<>(1000L),
                    new IsEqual<>(3000L)
                )
            )
        );
    }

    @Test
    void reportsBoundaries() {
        MatcherAssert.assertThat(
            "The description should include the session end",
            new SessionStoreContains<String, Long>(
                new HasKey<>("order-1"), new IsEqual<>(1000L), new IsEqual<>(2000L)
            ).toString(),
            new StringContains("ending at <2000L>")
        );
    }

    @Test
    void reportsMissingSessions(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "The diagnostic should identify the mismatch",
            StringDescription.asString(
                (final Description message) -> new SessionStoreContains<String, Long>(
                    new HasKey<>("order-1"), new IsEqual<>(1000L), new IsEqual<>(2000L)
                ).describeMismatch(
                    driver.getSessionStore("counts"), message
                )
            ),
            new StringContains("session store was empty")
        );
    }

    @Test
    void reportsWrongEnd(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "The diagnostic should identify the mismatch",
            StringDescription.asString(
                (final Description message) -> new SessionStoreContains<String, Long>(
                    new HasKey<>("order-1"), new IsEqual<>(1000L), new IsEqual<>(2000L)
                ).describeMismatch(
                    new SessionStoreContainsTest.Events(driver).value(), message
                )
            ),
            new StringContains("session end was <1500L>")
        );
    }

    @Test
    void reportsWrongStart(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "The diagnostic should identify the mismatch",
            StringDescription.asString(
                (final Description message) -> new SessionStoreContains<String, Long>(
                    new HasKey<>("order-1"), new IsEqual<>(1000L), new IsEqual<>(2000L)
                ).describeMismatch(
                    new SessionStoreContainsTest.Events(driver).value(), message
                )
            ),
            new StringContains("was <3000L>")
        );
    }

    @Test
    void identifiesSession(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "Incorrect boundaries should identify the key and interval",
            new Mismatch<>(
                new SessionStoreContains<String, Long>(
                    new HasKey<>("order-1"), new IsEqual<>(1000L), new IsEqual<>(5000L)
                ),
                new SessionStoreContainsTest.Events(driver).value()
            ).toString(),
            new StringContains("session \"order-1\" [1000, 1500]")
        );
    }

    /**
     * Events for a single order.
     *
     * @param driver Topology driver
     */
    private record Events(TopologyTestDriver driver)
        implements Scalar<SessionStore<String, Long>> {

        @Override
        public SessionStore<String, Long> value() {
            final TestInputTopic<String, String> input = this.driver.createInputTopic(
                "events", Serdes.String().serializer(), Serdes.String().serializer()
            );
            input.pipeInput("order-1", "placed", Instant.ofEpochMilli(1000L));
            input.pipeInput("order-1", "confirmed", Instant.ofEpochMilli(1500L));
            input.pipeInput("order-1", "sent", Instant.ofEpochMilli(3000L));
            return this.driver.getSessionStore("counts");
        }
    }
}
