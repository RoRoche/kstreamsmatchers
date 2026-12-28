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
import com.github.roroche.kstreamsmatchers.topology.StoreTopology;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.TopologyTestDriver;
import org.apache.kafka.streams.state.KeyValueStore;
import org.cactoos.Scalar;
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.AllOf;
import org.hamcrest.core.IsEqual;
import org.hamcrest.core.IsNot;
import org.hamcrest.core.StringStartsWith;
import org.junit.jupiter.api.Test;

/**
 * Assertions against real Kafka state stores.
 *
 * @since 0.0.5
 */
@SuppressWarnings("allpublic")
@TopologyTest(
    configuration = PassThroughConfiguration.class,
    topology = StoreTopology.class
)
final class StoreContainsTest {

    @Test
    void matchesBusinessValues(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "An entry should match independently of order",
            new StoreContainsTest.Orders(driver).value(),
            new StoreContains<>(
                new KeyValueMatches<>(new IsEqual<>("second"), new StringStartsWith("valid"))
            )
        );
    }

    @Test
    void rejectsWrongValues(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "The key and value must belong to one entry",
            new StoreContainsTest.Orders(driver).value(),
            new IsNot<>(
                new StoreContains<>(
                    new KeyValueMatches<>(new IsEqual<>("first"), new IsEqual<>("validated"))
                )
            )
        );
    }

    @Test
    void checksKeysAndSize(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "Read-only assertions should preserve both entries",
            new StoreContainsTest.Orders(driver).value(),
            new AllOf<>(
                new StoreContainsKey<>("first"),
                new StoreDoesNotContainKey<>("missing"),
                new IsNot<>(new StoreIsEmpty()),
                new StoreHasSize(2L)
            )
        );
    }

    @Test
    void rejectsWrongKeysAndSize(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "Wrong presence and size expectations should fail",
            new StoreContainsTest.Orders(driver).value(),
            new AllOf<>(
                new IsNot<>(new StoreContainsKey<>("absent")),
                new IsNot<>(new StoreDoesNotContainKey<>("second")),
                new IsNot<>(new StoreHasSize(1L))
            )
        );
    }

    @Test
    void matchesEmptyStores(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "A new store should be empty",
            driver.getKeyValueStore("orders-store"),
            new AllOf<>(new StoreIsEmpty(), new StoreHasSize(0L))
        );
    }

    /**
     * Two distinct orders.
     *
     * @param driver Topology driver
     */
    private record Orders(TopologyTestDriver driver)
        implements Scalar<KeyValueStore<String, String>> {

        @Override
        public KeyValueStore<String, String> value() {
            final TestInputTopic<String, String> input = this.driver.createInputTopic(
                "orders", Serdes.String().serializer(), Serdes.String().serializer()
            );
            input.pipeInput("first", "pending");
            input.pipeInput("second", "validated");
            return this.driver.getKeyValueStore("orders-store");
        }
    }
}
