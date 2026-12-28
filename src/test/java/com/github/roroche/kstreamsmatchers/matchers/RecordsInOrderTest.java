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

import org.cactoos.list.ListOf;
import org.hamcrest.MatcherAssert;
import org.hamcrest.core.IsEqual;
import org.hamcrest.core.StringContains;
import org.junit.jupiter.api.Test;

/**
 * Diagnostic checks for RecordsInOrder.
 *
 * @since 0.0.4
 */
@SuppressWarnings("allpublic")
final class RecordsInOrderTest {

    @Test
    void identifiesMissingTail() {
        MatcherAssert.assertThat(
            "The first difference should explain the failure",
            new Mismatch<>(
                new RecordsInOrder<String>(
                    new ListOf<>(new IsEqual<>("a"), new IsEqual<>("b"))
                ),
                new ListOf<>("a")
            ).toString(),
            new StringContains("missing record at index 1")
        );
    }

    @Test
    void identifiesExtraTail() {
        MatcherAssert.assertThat(
            "The first difference should explain the failure",
            new Mismatch<>(
                new RecordsInOrder<String>(
                    new ListOf<>(new IsEqual<>("a"), new IsEqual<>("b"))
                ),
                new ListOf<>("a", "b", "c")
            ).toString(),
            new StringContains("unexpected extra record at index 2")
        );
    }

    @Test
    void identifiesWrongOrder() {
        MatcherAssert.assertThat(
            "The first difference should explain the failure",
            new Mismatch<>(
                new RecordsInOrder<String>(
                    new ListOf<>(new IsEqual<>("a"), new IsEqual<>("b"))
                ),
                new ListOf<>("b", "a")
            ).toString(),
            new StringContains("out of order at index 0")
        );
    }

    @Test
    void identifiesWrongValue() {
        MatcherAssert.assertThat(
            "The first difference should explain the failure",
            new Mismatch<>(
                new RecordsInOrder<String>(
                    new ListOf<>(new IsEqual<>("a"), new IsEqual<>("b"))
                ),
                new ListOf<>("a", "c")
            ).toString(),
            new StringContains("index 1")
        );
    }

    @Test
    void leavesMatchingSnapshotUnchanged() {
        MatcherAssert.assertThat(
            "Matching observations should have no difference",
            new Mismatch<>(
                new RecordsInOrder<String>(new ListOf<>(new IsEqual<>("a"))),
                new ListOf<>("a")
            ).toString(),
            new IsEqual<>("")
        );
    }
}
