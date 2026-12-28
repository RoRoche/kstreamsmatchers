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

import com.github.roroche.kstreamsmatchers.KafkaRecord;
import com.github.roroche.kstreamsmatchers.configuration.PassThroughConfiguration;
import com.github.roroche.kstreamsmatchers.extensions.TopologyTest;
import com.github.roroche.kstreamsmatchers.extensions.WithTopologyTestDriver;
import com.github.roroche.kstreamsmatchers.topics.PipedOutputTopic;
import com.github.roroche.kstreamsmatchers.topology.PassThroughTopology;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.MockConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.apache.kafka.common.record.TimestampType;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.TopologyTestDriver;
import org.apache.kafka.streams.test.TestRecord;
import org.awaitility.pollinterval.FixedPollInterval;
import org.cactoos.Scalar;
import org.cactoos.list.ListOf;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.MatcherAssert;
import org.hamcrest.StringDescription;
import org.hamcrest.core.AllOf;
import org.hamcrest.core.IsEqual;
import org.hamcrest.core.IsNot;
import org.hamcrest.core.StringContains;
import org.hamcrest.core.StringStartsWith;
import org.junit.jupiter.api.Test;

/**
 * Record matching across Kafka sources.
 *
 * @since 0.0.4
 */
@SuppressWarnings({"allpublic", "JTCOP.RuleEveryTestHasProductionClass"})
@TopologyTest(
    configuration = PassThroughConfiguration.class,
    topology = PassThroughTopology.class
)
final class RecordMatchingTest {

    @Test
    void describesOriginalOutputAfterMatching(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "The mismatch should describe the original output",
            new RecordMatchingTest.Mismatch<>(
                new OutputTopicContains<>(new KeyValue<>("other", "expected")),
                new PipedOutputTopic<>(
                    driver.createInputTopic(
                        "input-topic", Serdes.String().serializer(), Serdes.String().serializer()
                    ),
                    driver.createOutputTopic(
                        "output-topic", Serdes.String().deserializer(), Serdes.String().deserializer()
                    )
                ).apply("order", "original")
            ).toString(),
            new StringContains("original")
        );
    }

    @Test
    void matchesRecordPropertiesTogether() {
        MatcherAssert.assertThat(
            "All expectations should apply to the same record",
            new KafkaRecord<>(new TestRecord<>("order-1", "valid", Instant.ofEpochMilli(42L))),
            new AllOf<>(
                new KeyValueMatches<>(new StringStartsWith("order"), new StringContains("ali")),
                new HasTimestamp(new IsEqual<>(42L)),
                new IsNot<>(new IsTombstone())
            )
        );
    }

    @Test
    @SuppressWarnings("nullfree")
    void matchesDeletedValues() {
        MatcherAssert.assertThat(
            "A null value should mark a tombstone",
            new KafkaRecord<>(new ConsumerRecord<>("orders", 0, 0L, "id", (String) null)),
            new IsTombstone()
        );
    }

    @Test
    void rejectsMissingTime() {
        MatcherAssert.assertThat(
            "Absent consumer timestamps should never match",
            new KafkaRecord<>(new ConsumerRecord<>("orders", 0, 0L, "id", "value")),
            new IsNot<>(new HasTimestamp(new IsEqual<>(ConsumerRecord.NO_TIMESTAMP)))
        );
    }

    @Test
    void matchesDomainValuesFromOutput(
        @WithTopologyTestDriver final TopologyTestDriver driver
    ) {
        MatcherAssert.assertThat(
            "A domain matcher should accept the topology output",
            new PipedOutputTopic<>(
                driver.createInputTopic(
                    "input-topic", Serdes.String().serializer(), Serdes.String().serializer()
                ),
                driver.createOutputTopic(
                    "output-topic", Serdes.String().deserializer(), Serdes.String().deserializer()
                )
            ).apply("order-123", "validated"),
            new OutputTopicContains<>(
                new KeyValueMatches<>(new IsEqual<>("order-123"), new StringStartsWith("valid"))
            )
        );
    }

    @Test
    void matchesDomainValuesFromConsumer() {
        MatcherAssert.assertThat(
            "Consumer should match records in order",
            new RecordMatchingTest.Orders().value(),
            new ConsumerPolls<>(
                new KeyValueMatches<>(new IsEqual<>("order-123"), new StringStartsWith("valid")),
                new HasValue<>("shipped")
            )
        );
    }

    @Test
    void reportsOriginalConsumerValue() {
        MatcherAssert.assertThat(
            "Failure should retain the first polled value",
            new RecordMatchingTest.Mismatch<>(
                new ConsumerPolls<String, String>(
                    Duration.ofSeconds(1),
                    new FixedPollInterval(Duration.ofMillis(10)),
                    new KeyValueMatches<>(new IsEqual<>("order-123"), new StringContains("lost")),
                    new HasValue<>("shipped")
                ),
                new RecordMatchingTest.Orders().value()
            ).toString(),
            new StringContains("was \"validated\"")
        );
    }

    @Test
    void matchesConsumerTime() {
        MatcherAssert.assertThat(
            "Epoch zero should be a valid consumer timestamp",
            new KafkaRecord<>(
                new ConsumerRecord<>(
                    "orders", 0, 0L, 0L, TimestampType.CREATE_TIME, 1, 1,
                    "key", "value", new RecordHeaders(), Optional.empty()
                )
            ),
            new HasTimestamp(new IsEqual<>(0L))
        );
    }

    @Test
    void describesMissingTime() {
        MatcherAssert.assertThat(
            "Missing time should be explicit",
            new RecordMatchingTest.Mismatch<>(
                new HasTimestamp(new IsEqual<>(0L)),
                new KafkaRecord<>(new TestRecord<>("key", "value"))
            ).toString(),
            new StringContains("timestamp was missing")
        );
    }

    @Test
    void describesWrongTime() {
        MatcherAssert.assertThat(
            "The timestamp matcher should describe the actual time",
            new RecordMatchingTest.Mismatch<>(
                new HasTimestamp(new IsEqual<>(1L)),
                new KafkaRecord<>(new TestRecord<>("key", "value", Instant.EPOCH))
            ).toString(),
            new StringContains("was <0L>")
        );
    }

    @Test
    void describesKeyFailure() {
        MatcherAssert.assertThat(
            "A key mismatch should describe the actual key",
            new RecordMatchingTest.Mismatch<>(
                new KeyValueMatches<>(new StringStartsWith("abc"), new IsEqual<>("value")),
                new KafkaRecord<>(new TestRecord<>("wrong", "value"))
            ).toString(),
            new StringContains("was \"wrong\"")
        );
    }

    @Test
    void describesCombinedExpectations() {
        MatcherAssert.assertThat(
            "Each expectation should contribute to the description",
            new AllOf<KafkaRecord<String, String>>(
                new KeyValueMatches<>(new IsEqual<>("key"), new IsEqual<>("value")),
                new HasTimestamp(new IsEqual<>(42L)),
                new IsTombstone()
            ).toString(),
            new AllOf<>(
                new StringContains("key"),
                new StringContains("value"),
                new StringContains("timestamp matching <42L>"),
                new StringContains("tombstone")
            )
        );
    }

    @Test
    @SuppressWarnings("nullfree")
    void describesNullHeaderValue() {
        MatcherAssert.assertThat(
            "A present header with null bytes should reach the nested matcher",
            new RecordMatchingTest.Mismatch<>(
                new HasHeaders("id", new byte[0]),
                new KafkaRecord<>(new RecordHeaders().add("id", null), "key", "value")
            ).toString(),
            new StringContains("was null")
        );
    }

    @Test
    void explainsLegacyValueMismatch() {
        MatcherAssert.assertThat(
            "Existing matchers should delegate the value mismatch",
            new RecordMatchingTest.Mismatch<>(
                new HasRecord<>("key", "expected"),
                new KafkaRecord<>(new TestRecord<>("key", "actual"))
            ).toString(),
            new StringContains("was \"actual\"")
        );
    }

    /**
     * Consumer with two order events.
     *
     * @since 0.0.4
     */
    private record Orders() implements Scalar<MockConsumer<String, String>> {

        @Override
        public MockConsumer<String, String> value() {
            final MockConsumer<String, String> consumer = new MockConsumer<>("earliest");
            final TopicPartition partition = new TopicPartition("orders", 0);
            consumer.assign(new ListOf<>(partition));
            consumer.updateBeginningOffsets(Map.of(partition, 0L));
            consumer.addRecord(new ConsumerRecord<>("orders", 0, 0L, "order-123", "validated"));
            consumer.addRecord(new ConsumerRecord<>("orders", 0, 1L, "order-123", "shipped"));
            return consumer;
        }
    }

    /**
     * Diagnostic after repeated evaluations.
     *
     * @param matcher Matcher under test
     * @param actual Actual source
     * @param <T> Source type
     */
    private record Mismatch<T>(Matcher<? super T> matcher, T actual) {

        @Override
        public String toString() {
            final Description message = new StringDescription();
            this.matcher.matches(this.actual);
            this.matcher.matches(this.actual);
            this.matcher.describeMismatch(this.actual, message);
            return message.toString();
        }
    }
}
