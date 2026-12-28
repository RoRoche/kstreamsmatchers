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
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import org.apache.kafka.common.header.internals.RecordHeaders;
import org.apache.kafka.streams.test.TestRecord;
import org.hamcrest.Description;
import org.hamcrest.MatcherAssert;
import org.hamcrest.TypeSafeMatcher;
import org.hamcrest.core.AllOf;
import org.hamcrest.core.IsEqual;
import org.hamcrest.core.IsNot;
import org.hamcrest.core.IsNull;
import org.hamcrest.core.StringContains;
import org.junit.jupiter.api.Test;

/**
 * Diagnostic checks for RecordDiagnostics.
 *
 * @since 0.0.4
 */
@SuppressWarnings({"allpublic", "staticfree", "JTCOP.RuleEveryTestHasProductionClass"})
final class RecordDiagnosticsTest {

    @Test
    void identifiesWrongKey() {
        MatcherAssert.assertThat(
            "The diagnostic should identify the failing field",
            new Mismatch<>(
                new HasKey<>("required"),
                new KafkaRecord<>(new TestRecord<>("id", "pending", Instant.EPOCH))
            ).toString(),
            new StringContains("key: was")
        );
    }

    @Test
    void identifiesWrongValue() {
        MatcherAssert.assertThat(
            "The diagnostic should identify the failing field",
            new Mismatch<>(
                new HasValue<>("validated"),
                new KafkaRecord<>(new TestRecord<>("id", "pending", Instant.EPOCH))
            ).toString(),
            new StringContains("value: was")
        );
    }

    @Test
    @SuppressWarnings("nullfree")
    void identifiesTombstone() {
        MatcherAssert.assertThat(
            "The diagnostic should identify the failing field",
            new Mismatch<>(
                new HasValue<>("validated"),
                new KafkaRecord<>(new TestRecord<>("id", (String) null, Instant.EPOCH))
            ).toString(),
            new StringContains("unexpected tombstone")
        );
    }

    @Test
    void identifiesLiveValue() {
        MatcherAssert.assertThat(
            "The diagnostic should identify the failing field",
            new Mismatch<>(
                new IsTombstone(),
                new KafkaRecord<>(new TestRecord<>("id", "secret", Instant.EPOCH))
            ).toString(),
            new StringContains("non-null value")
        );
    }

    @Test
    void namesMissingHeader() {
        MatcherAssert.assertThat(
            "The diagnostic should identify the failing field",
            new Mismatch<>(
                new HasHeaders("event-type", new byte[0]),
                new KafkaRecord<>(new TestRecord<>("id", "pending", Instant.EPOCH))
            ).toString(),
            new StringContains("event-type")
        );
    }

    @Test
    void labelsTimestamp() {
        MatcherAssert.assertThat(
            "The diagnostic should identify the failing field",
            new Mismatch<>(
                new HasTimestamp(new IsEqual<>(1L)),
                new KafkaRecord<>(new TestRecord<>("id", "pending", Instant.EPOCH))
            ).toString(),
            new StringContains("timestamp: was <0L>")
        );
    }

    @Test
    void reportsIndependentFailures() {
        MatcherAssert.assertThat(
            "All failing fields should appear without unrelated headers",
            new Mismatch<>(
                new HasRecord<>(
                    new HasHeaders("kind", new byte[0]),
                    new HasKey<>("order"),
                    new HasValue<>("validated")
                ),
                new KafkaRecord<>(
                    new RecordHeaders().add("private", new byte[0]), "id", "pending"
                )
            ).toString(),
            new AllOf<>(
                new StringContains("kind"),
                new StringContains("key: was"),
                new StringContains("value: was"),
                new IsNot<>(new StringContains("private"))
            )
        );
    }

    @Test
    void preservesDomainFailure() {
        MatcherAssert.assertThat(
            "The consumer controls its own value diagnostic",
            new Mismatch<>(
                new KeyValueMatches<>(new IsEqual<>("id"), new RecordDiagnosticsTest.Validated()),
                new KafkaRecord<>(new TestRecord<>("id", "PENDING"))
            ).toString(),
            new StringContains("actual status: PENDING")
        );
    }

    @Test
    void limitsLargeValues() {
        MatcherAssert.assertThat(
            "A large payload should not appear in full",
            new Mismatch<>(
                new HasValue<>("expected"),
                new KafkaRecord<>(new TestRecord<>("id", "x".repeat(300)))
            ).toString(),
            new IsNot<>(new StringContains("x".repeat(200)))
        );
    }

    @Test
    void omitsMatchingValue() {
        MatcherAssert.assertThat(
            "Matching values should stay out of key diagnostics",
            new Mismatch<>(
                new HasRecord<>("expected", "secret"),
                new KafkaRecord<>(new TestRecord<>("actual", "secret"))
            ).toString(),
            new IsNot<>(new StringContains("secret"))
        );
    }

    @Test
    void delegatesHeaderMismatch() {
        MatcherAssert.assertThat(
            "Custom header expectations should control the byte representation",
            new Mismatch<>(
                new HasHeaders("event", new IsNull<byte[]>()),
                new KafkaRecord<>(
                    new RecordHeaders().add("event", "abc".getBytes(StandardCharsets.UTF_8)),
                    "id",
                    "pending"
                )
            ).toString(),
            new AllOf<>(
                new StringContains("header \"event\": was ["),
                new IsNot<>(new StringContains("abc"))
            )
        );
    }

    /**
     * Business matcher with a domain-specific explanation.
     *
     * @since 0.0.4
     */
    // @checkstyle ProtectedMethodInFinalClassCheck (25 lines)
    private static final class Validated extends TypeSafeMatcher<String> {

        @Override
        public void describeTo(final Description message) {
            message.appendText("expected status: VALIDATED");
        }

        @Override
        protected boolean matchesSafely(final String value) {
            return "VALIDATED".equals(value);
        }

        @Override
        protected void describeMismatchSafely(final String value, final Description message) {
            message.appendText("actual status: ").appendText(value);
        }
    }
}
