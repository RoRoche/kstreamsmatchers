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
import com.github.roroche.kstreamsmatchers.topology.WindowStoreTopology;
import java.time.Instant;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.TopologyTestDriver;
import org.apache.kafka.streams.state.WindowStore;
import org.cactoos.Scalar;
import org.hamcrest.BaseMatcher;
import org.hamcrest.Description;
import org.hamcrest.MatcherAssert;
import org.hamcrest.StringDescription;
import org.hamcrest.core.AllOf;
import org.hamcrest.core.IsEqual;
import org.hamcrest.core.IsNot;
import org.hamcrest.core.StringContains;
import org.hamcrest.core.StringStartsWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

/**
 * Assertions against real Kafka state stores.
 *
 * @since 0.0.4
 */
@SuppressWarnings("allpublic")
@TopologyTest(
    configuration = PassThroughConfiguration.class,
    topology = WindowStoreTopology.class
)
final class WindowStoreContainsTest {

    @Test
    void includesLowerBound(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "The lower bound should include a window start",
            new WindowStoreContainsTest.Events(driver).value(),
            new WindowStoreContains<>(
                Instant.ofEpochMilli(1000L),
                Instant.ofEpochMilli(2000L),
                new AllOf<>(
                    new KeyValueMatches<>(new StringStartsWith("order"), new IsEqual<>(2L)),
                    new HasTimestamp(new IsEqual<>(1000L))
                )
            )
        );
    }

    @Test
    void includesUpperBound(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "The upper bound should include a window start",
            new WindowStoreContainsTest.Events(driver).value(),
            new WindowStoreContains<>(
                Instant.ofEpochMilli(2000L),
                Instant.ofEpochMilli(3000L),
                new AllOf<>(
                    new KeyValueMatches<>(new StringStartsWith("order"), new IsEqual<>(1L)),
                    new HasTimestamp(new IsEqual<>(3000L))
                )
            )
        );
    }

    @Test
    void excludesOutsideWindows(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "No window should start between these bounds",
            new WindowStoreContainsTest.Events(driver).value(),
            new IsNot<>(
                new WindowStoreContains<>(
                    Instant.ofEpochMilli(1001L),
                    Instant.ofEpochMilli(2999L),
                    new AllOf<>(
                        new KeyValueMatches<>(new StringStartsWith("order"), new IsEqual<>(2L)),
                        new HasTimestamp(new IsEqual<>(1000L))
                    )
                )
            )
        );
    }

    @Test
    void rejectsDifferentStart(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "A timestamp matcher should reject other starts",
            new WindowStoreContainsTest.Events(driver).value(),
            new IsNot<>(
                new WindowStoreContains<>(
                    Instant.ofEpochMilli(1000L),
                    Instant.ofEpochMilli(3000L),
                    new AllOf<>(
                        new KeyValueMatches<>(new StringStartsWith("order"), new IsEqual<>(2L)),
                        new HasTimestamp(new IsEqual<>(2000L))
                    )
                )
            )
        );
    }

    @Test
    void describesRange() {
        MatcherAssert.assertThat(
            "Both bounds should appear in the description",
            new WindowStoreContains<String, Long>(
                Instant.EPOCH, Instant.ofEpochMilli(3000L), new HasValue<>(99L)
            ).toString(),
            new StringContains("1970-01-01T00:00:03Z")
        );
    }

    @Test
    void reportsMissingWindows(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "The diagnostic should identify the mismatch",
            StringDescription.asString(
                (final Description message) -> new WindowStoreContains<String, Long>(
                    Instant.EPOCH, Instant.ofEpochMilli(3000L), new HasValue<>(99L)
                ).describeMismatch(
                    driver.getWindowStore("counts"), message
                )
            ),
            new StringContains("no windows in range")
        );
    }

    @Test
    void reportsWrongAggregate(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "The diagnostic should identify the mismatch",
            StringDescription.asString(
                (final Description message) -> new WindowStoreContains<String, Long>(
                    Instant.EPOCH, Instant.ofEpochMilli(3000L), new HasValue<>(99L)
                ).describeMismatch(
                    new WindowStoreContainsTest.Events(driver).value(), message
                )
            ),
            new StringContains("was <2L>")
        );
    }

    @Test
    void propagatesDomainFailureDuringIteration(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        Assertions.assertThrows(
            IllegalArgumentException.class,
            new Evaluation(
                new WindowStoreContains<>(
                    Instant.EPOCH,
                    Instant.ofEpochMilli(3000L),
                    new HasValue<>(new WindowStoreContainsTest.InvalidAggregate())
                ),
                new WindowStoreContainsTest.Events(driver).value()
            ),
            "The original exception should reach the caller"
        );
    }

    @Test
    void includesQueryBounds(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "An empty range should name its boundaries",
            new Mismatch<>(
                new WindowStoreContains<String, Long>(
                    Instant.EPOCH, Instant.ofEpochMilli(1000L), new HasKey<>("abc")
                ),
                driver.getWindowStore("counts")
            ).toString(),
            new StringContains("[0, 1000]")
        );
    }

    /**
     * Simulate a failing business rule.
     *
     * @since 0.0.4
     */
    @SuppressWarnings("staticfree")
    private static final class InvalidAggregate extends BaseMatcher<Long> {

        @Override
        public boolean matches(final Object value) {
            throw new IllegalArgumentException("Invalid aggregate");
        }

        @Override
        public void describeTo(final Description description) {
            description.appendText("a valid aggregate");
        }
    }

    /**
     * Evaluate the matcher after both inputs have been constructed.
     *
     * @param matcher Window expectation
     * @param store Populated store
     */
    private record Evaluation(
        WindowStoreContains<String, Long> matcher,
        WindowStore<String, Long> store
    ) implements Executable {

        @Override
        public void execute() {
            this.matcher.matches(this.store);
        }
    }

    /**
     * Events for a single order.
     *
     * @param driver Topology driver
     */
    private record Events(TopologyTestDriver driver)
        implements Scalar<WindowStore<String, Long>> {

        @Override
        public WindowStore<String, Long> value() {
            final TestInputTopic<String, String> input = this.driver.createInputTopic(
                "events", Serdes.String().serializer(), Serdes.String().serializer()
            );
            input.pipeInput("order-1", "placed", Instant.ofEpochMilli(1000L));
            input.pipeInput("order-1", "confirmed", Instant.ofEpochMilli(1500L));
            input.pipeInput("order-1", "sent", Instant.ofEpochMilli(3000L));
            return this.driver.getWindowStore("counts");
        }
    }
}
