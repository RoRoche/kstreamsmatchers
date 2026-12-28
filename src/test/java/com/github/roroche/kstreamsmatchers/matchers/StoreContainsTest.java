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
import org.hamcrest.Description;
import org.hamcrest.MatcherAssert;
import org.hamcrest.StringDescription;
import org.hamcrest.core.AllOf;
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

    @Test
    void describesRequiredKey() {
        MatcherAssert.assertThat(
            "The expected key should appear in the description",
            new StoreContainsKey<>("abc").toString(),
            new StringContains("with key \"abc\"")
        );
    }

    @Test
    void describesForbiddenKey() {
        MatcherAssert.assertThat(
            "The expected key should appear in the description",
            new StoreDoesNotContainKey<>("abc").toString(),
            new StringContains("without key \"abc\"")
        );
    }

    @Test
    void reportsMissingKey(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "The diagnostic should identify the mismatch",
            StringDescription.asString(
                (final Description message) -> new StoreContainsKey<>("abc").describeMismatch(
                    driver.getKeyValueStore("orders-store"), message
                )
            ),
            new StringContains("was missing")
        );
    }

    @Test
    void reportsForbiddenKey(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "The diagnostic should identify the mismatch",
            StringDescription.asString(
                (final Description message) -> new StoreDoesNotContainKey<>(
                    "first"
                ).describeMismatch(
                    new StoreContainsTest.Orders(driver).value(), message
                )
            ),
            new StringContains("was present")
        );
    }

    @Test
    void reportsWrongValue(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "The diagnostic should identify the mismatch",
            StringDescription.asString(
                (final Description message) -> new StoreContains<String, String>(
                    new HasValue<>("shipped")
                ).describeMismatch(
                    new StoreContainsTest.Orders(driver).value(), message
                )
            ),
            new StringContains("pending")
        );
    }

    @Test
    void reportsEmptyStore(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "Missing entries need a clear diagnostic",
            new Mismatch<>(
                new StoreContains<String, String>(new HasKey<>("id")),
                driver.getKeyValueStore("orders-store")
            ).toString(),
            new StringContains("store was empty")
        );
    }

    @Test
    void reportsEntryKey(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "A failed value should identify its entry",
            new Mismatch<>(
                new StoreContains<String, String>(new HasValue<>("wrong")),
                new StoreContainsTest.Orders(driver).value()
            ).toString(),
            new StringContains("entry with key \"first\"")
        );
    }

    @Test
    void describesStoreExpectation() {
        MatcherAssert.assertThat(
            "The store description should include the expected value",
            new StoreContains<String, String>(new HasValue<>("shipped")).toString(),
            new StringContains("shipped")
        );
    }

    @Test
    void limitsExamples(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "Only three distinct examples should appear in lexical order",
            new Mismatch<>(
                new StoreContains<String, String>(new HasValue<>("wrong")),
                new StoreContainsTest.ManyOrders(driver).value()
            ).toString(),
            new AllOf<>(
                new StringContains("alpha"),
                new StringContains("bravo"),
                new StringContains("charlie"),
                new IsNot<>(new StringContains("delta"))
            )
        );
    }

    /**
     * More records than the sample limit.
     *
     * @param driver Topology driver
     */
    private record ManyOrders(TopologyTestDriver driver)
        implements Scalar<KeyValueStore<String, String>> {

        @Override
        public KeyValueStore<String, String> value() {
            final TestInputTopic<String, String> input = this.driver.createInputTopic(
                "orders", Serdes.String().serializer(), Serdes.String().serializer()
            );
            input.pipeInput("delta", "pending");
            input.pipeInput("charlie", "pending");
            input.pipeInput("alpha", "pending");
            input.pipeInput("bravo", "pending");
            return this.driver.getKeyValueStore("orders-store");
        }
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
