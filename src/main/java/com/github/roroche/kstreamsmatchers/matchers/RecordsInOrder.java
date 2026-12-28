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

import java.util.List;
import java.util.stream.IntStream;
import org.cactoos.list.ListOf;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;
import org.hamcrest.collection.IsIterableContainingInAnyOrder;
import org.hamcrest.collection.IsIterableContainingInOrder;

/**
 * Compare a repeatable snapshot in encounter order and explain the first difference.
 * <pre>{@code
 * MatcherAssert.assertThat(
 *     List.copyOf(topic.readRecordsToList()),
 *     new RecordsInOrder<>(new ListOf<>(new HasTestRecord<>(order)))
 * );
 * }</pre>
 *
 * @param <T> Snapshot element type
 * @since 0.0.4
 */
// @checkstyle ProtectedMethodInFinalClassCheck (100 lines)
@SuppressWarnings("allpublic")
public final class RecordsInOrder<T> extends TypeSafeMatcher<Iterable<? extends T>> {

    /**
     * Fixed sequence of record expectations.
     */
    private final List<Matcher<? super T>> expected;

    /**
     * Require one record per expectation.
     *
     * @param expected Ordered matchers
     */
    public RecordsInOrder(final List<? extends Matcher<? super T>> expected) {
        this.expected = new ListOf<>(expected);
    }

    @Override
    public void describeTo(final Description description) {
        description.appendList("records in order [", ", ", "]", this.expected);
    }

    @Override
    protected boolean matchesSafely(final Iterable<? extends T> actual) {
        return new IsIterableContainingInOrder<>(this.expected).matches(actual);
    }

    @Override
    protected void describeMismatchSafely(
        final Iterable<? extends T> actual, final Description description
    ) {
        final List<T> items = new ListOf<>(actual);
        final int common = Math.min(items.size(), this.expected.size());
        final int index = IntStream.range(0, common).filter(
            (final int pos) -> !this.expected.get(pos).matches(items.get(pos))
        ).findFirst().orElse(common);
        if (items.size() < this.expected.size()) {
            description.appendText("no item was ").appendDescriptionOf(this.expected.get(index))
                .appendText("; missing record at index ").appendText(Integer.toString(index));
        } else if (items.size() > this.expected.size()) {
            description.appendText("unexpected extra record at index ")
                .appendText(Integer.toString(index));
        } else if (index < common) {
            description.appendText("item");
            if (new IsIterableContainingInAnyOrder<>(this.expected).matches(items)) {
                description.appendText(" out of order at index ");
            } else {
                description.appendText(" mismatch at index ");
            }
            description.appendText(Integer.toString(index)).appendText(": ");
            this.expected.get(index).describeMismatch(items.get(index), description);
        }
    }
}
