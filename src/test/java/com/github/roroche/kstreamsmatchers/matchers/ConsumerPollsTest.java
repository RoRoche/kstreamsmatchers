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

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.MockConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.streams.KeyValue;
import org.awaitility.core.ConditionTimeoutException;
import org.awaitility.pollinterval.FixedPollInterval;
import org.cactoos.Scalar;
import org.cactoos.list.ListOf;
import org.cactoos.map.MapEntry;
import org.hamcrest.MatcherAssert;
import org.hamcrest.StringDescription;
import org.hamcrest.core.AllOf;
import org.hamcrest.core.IsEqual;
import org.hamcrest.core.IsNot;
import org.hamcrest.core.StringContains;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test class for {@link ConsumerPolls}.
 *
 * @since 0.0.3
 */
@SuppressWarnings({"allpublic", "allfinal", "staticfree", "JTCOP.RuleProhibitStaticFields"})
final class ConsumerPollsTest {

    /**
     * Constant for test topic.
     */
    private static final String TOPIC = "topic";

    /**
     * Constant for hello.
     */
    private static final String HELLO = "hello";

    /**
     * Constant for kafka.
     */
    private static final String KAFKA = "kafka";

    @Test
    void matchesFromKeyValueVarargs() {
        final MockConsumer<String, Long> consumer = new ConsumerPollsTest.Consumer().value();
        consumer.addRecord(
            new ConsumerRecord<>(
                ConsumerPollsTest.TOPIC, 0, 0, ConsumerPollsTest.HELLO, 1L
            )
        );
        consumer.addRecord(
            new ConsumerRecord<>(
                ConsumerPollsTest.TOPIC, 0, 1, ConsumerPollsTest.KAFKA, 2L
            )
        );
        MatcherAssert.assertThat(
            "When the consumer polls the expected records, the matcher should match",
            consumer,
            new ConsumerPolls<>(
                Duration.ofSeconds(2),
                new FixedPollInterval(Duration.ofMillis(50)),
                new KeyValue<>(ConsumerPollsTest.HELLO, 1L),
                new KeyValue<>(ConsumerPollsTest.KAFKA, 2L)
            )
        );
    }

    @Test
    void matchesFromMapEntryVarargs() {
        final MockConsumer<String, Long> consumer = new ConsumerPollsTest.Consumer().value();
        consumer.addRecord(
            new ConsumerRecord<>(
                ConsumerPollsTest.TOPIC, 0, 0, ConsumerPollsTest.HELLO, 1L
            )
        );
        MatcherAssert.assertThat(
            "When constructed from Map.Entry varargs, the matcher should match the polled records",
            consumer,
            new ConsumerPolls<>(
                Duration.ofSeconds(2),
                new FixedPollInterval(Duration.ofMillis(50)),
                new MapEntry<>(ConsumerPollsTest.HELLO, 1L)
            )
        );
    }

    @Test
    void matchesFromListOfMatchers() {
        final MockConsumer<String, Long> consumer = new ConsumerPollsTest.Consumer().value();
        consumer.addRecord(
            new ConsumerRecord<>(
                ConsumerPollsTest.TOPIC, 0, 0, ConsumerPollsTest.HELLO, 1L
            )
        );
        MatcherAssert.assertThat(
            "When constructed from a list of record matchers, the matcher should match the polled records",
            consumer,
            new ConsumerPolls<>(
                Duration.ofSeconds(2),
                new FixedPollInterval(Duration.ofMillis(50)),
                List.of(new HasRecord<>(ConsumerPollsTest.HELLO, 1L))
            )
        );
    }

    @Test
    void matchesUsingDefaultTimeoutAndInterval() {
        final MockConsumer<String, Long> consumer = new ConsumerPollsTest.Consumer().value();
        consumer.addRecord(
            new ConsumerRecord<>(
                ConsumerPollsTest.TOPIC, 0, 0, ConsumerPollsTest.HELLO, 1L
            )
        );
        MatcherAssert.assertThat(
            "When using the default timeout and interval, the matcher should still match",
            consumer,
            new ConsumerPolls<>(new KeyValue<>(ConsumerPollsTest.HELLO, 1L))
        );
    }

    @Test
    void doesNotMatchWhenRecordOrderDiffers() {
        final MockConsumer<String, Long> consumer = new ConsumerPollsTest.Consumer().value();
        consumer.addRecord(
            new ConsumerRecord<>(
                ConsumerPollsTest.TOPIC, 0, 0, ConsumerPollsTest.HELLO, 1L
            )
        );
        consumer.addRecord(
            new ConsumerRecord<>(
                ConsumerPollsTest.TOPIC, 0, 1, ConsumerPollsTest.KAFKA, 2L
            )
        );
        MatcherAssert.assertThat(
            "When the polled records are out of the expected order, the matcher should not match",
            new ConsumerPolls<>(
                Duration.ofSeconds(2),
                new FixedPollInterval(Duration.ofMillis(50)),
                new KeyValue<>(ConsumerPollsTest.KAFKA, 2L),
                new KeyValue<>(ConsumerPollsTest.HELLO, 1L)
            ).matches(consumer),
            new IsEqual<>(false)
        );
    }

    @Test
    void throwsWhenExpectedNumberOfRecordsIsNeverPolledBeforeTimeout() {
        try (MockConsumer<String, Long> consumer = new ConsumerPollsTest.Consumer().value()) {
            consumer.addRecord(
                new ConsumerRecord<>(
                    ConsumerPollsTest.TOPIC, 0, 0, ConsumerPollsTest.HELLO, 1L
                )
            );
            final ConsumerPolls<String, Long> matcher = new ConsumerPolls<>(
                Duration.ofMillis(300),
                new FixedPollInterval(Duration.ofMillis(50)),
                new KeyValue<>(ConsumerPollsTest.HELLO, 1L),
                new KeyValue<>(ConsumerPollsTest.KAFKA, 2L)
            );
            Assertions.assertThrows(
                ConditionTimeoutException.class,
                () -> matcher.matches(consumer),
                "The matcher should timeout when the expected records are never polled."
            );
        }
    }

    @Test
    void describesMismatchWhenPolledRecordsDoNotMatch() {
        final MockConsumer<String, Long> consumer = new ConsumerPollsTest.Consumer().value();
        consumer.addRecord(
            new ConsumerRecord<>(
                ConsumerPollsTest.TOPIC, 0, 0, ConsumerPollsTest.HELLO, 1L
            )
        );
        consumer.addRecord(
            new ConsumerRecord<>(
                ConsumerPollsTest.TOPIC, 0, 1, "other", 99L
            )
        );
        final StringDescription description = new StringDescription();
        new ConsumerPolls<>(
            Duration.ofSeconds(2),
            new FixedPollInterval(Duration.ofMillis(50)),
            new KeyValue<>(ConsumerPollsTest.HELLO, 1L),
            new KeyValue<>(ConsumerPollsTest.KAFKA, 2L)
        ).describeMismatch(consumer, description);
        MatcherAssert.assertThat(
            "The mismatch description should explain why the matcher failed",
            description.toString(),
            new AllOf<>(
                new StringContains("was item"),
                new StringContains("key=other"),
                new StringContains("value=99")
            )
        );
    }

    @Test
    void describesMismatchWithDetailsFromTheDelegateMatcher() {
        final MockConsumer<String, Long> consumer = new ConsumerPollsTest.Consumer().value();
        consumer.addRecord(
            new ConsumerRecord<>(
                ConsumerPollsTest.TOPIC, 0, 0, "other", 99L
            )
        );
        final StringDescription description = new StringDescription();
        new ConsumerPolls<>(
            Duration.ofSeconds(2),
            new FixedPollInterval(Duration.ofMillis(50)),
            new KeyValue<>(ConsumerPollsTest.HELLO, 1L)
        ).describeMismatch(consumer, description);
        MatcherAssert.assertThat(
            "Matcher contributes actual record details, not just the leading 'was' text",
            description.toString(),
            new IsNot<>(new IsEqual<>("was "))
        );
    }

    @Test
    void describesExpectedRecords() {
        final StringDescription description = new StringDescription();
        new ConsumerPolls<>(new KeyValue<>(ConsumerPollsTest.HELLO, 1L)).describeTo(description);
        MatcherAssert.assertThat(
            "The description should mention the expected records",
            description.toString(),
            new StringContains(ConsumerPollsTest.HELLO)
        );
    }

    @Test
    void diagnosesPartialBatchAfterTimeout() {
        MatcherAssert.assertThat(
            "A timeout should preserve the original count and the missing index",
            new ConsumerPollsTest.TimedOut(new ConsumerPollsTest.Consumer().value()).toString(),
            new AllOf<>(
                new StringContains("expected 2 records, received 1"),
                new StringContains("missing record at index 1")
            )
        );
    }

    /**
     * Inspect a timeout after more data becomes available.
     *
     * @param source Consumer with a single assigned partition
     */
    private record TimedOut(MockConsumer<String, Long> source) {

        @Override
        public String toString() {
            this.source.addRecord(
                new ConsumerRecord<>(ConsumerPollsTest.TOPIC, 0, 0L, "a", 1L)
            );
            final ConsumerPolls<String, Long> matcher = new ConsumerPolls<>(
                Duration.ofMillis(300L),
                new FixedPollInterval(Duration.ofMillis(10L)),
                new KeyValue<>("a", 1L), new KeyValue<>("b", 2L)
            );
            final StringDescription message = new StringDescription();
            try {
                matcher.matches(this.source);
            } catch (final ConditionTimeoutException failure) {
                message.appendText(failure.getMessage());
            }
            this.source.addRecord(
                new ConsumerRecord<>(ConsumerPollsTest.TOPIC, 0, 1L, "b", 2L)
            );
            matcher.describeMismatch(this.source, message);
            return message.toString();
        }
    }

    /**
     * Builds a {@link MockConsumer} assigned to a single partition, ready to have records added.
     *
     * @since 0.0.3
     */
    private static final class Consumer implements Scalar<MockConsumer<String, Long>> {

        @Override
        public MockConsumer<String, Long> value() {
            final MockConsumer<String, Long> consumer = new MockConsumer<>("earliest");
            final TopicPartition partition = new TopicPartition(ConsumerPollsTest.TOPIC, 0);
            consumer.assign(new ListOf<>(partition));
            final Map<TopicPartition, Long> beginning = new HashMap<>();
            beginning.put(partition, 0L);
            consumer.updateBeginningOffsets(beginning);
            return consumer;
        }
    }
}
