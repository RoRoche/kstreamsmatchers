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

import com.github.roroche.kstreamsmatchers.WithTimestamp;
import java.util.Optional;
import org.hamcrest.Description;
import org.hamcrest.Matcher;
import org.hamcrest.TypeSafeMatcher;

/**
 * Match a present timestamp, e.g. {@code new HasTimestamp(new IsEqual<>(42L))}.
 *
 * @since 0.0.4
 */
// @checkstyle ProtectedMethodInFinalClassCheck (60 lines)
@SuppressWarnings("allpublic")
public final class HasTimestamp extends TypeSafeMatcher<WithTimestamp> {

    /**
     * Millisecond expectation.
     */
    private final Matcher<? super Long> expected;

    /**
     * Match epoch milliseconds.
     *
     * @param expected Timestamp matcher
     */
    public HasTimestamp(final Matcher<? super Long> expected) {
        this.expected = expected;
    }

    @Override
    public void describeTo(final Description description) {
        description.appendText("timestamp matching ").appendDescriptionOf(this.expected);
    }

    @Override
    protected boolean matchesSafely(final WithTimestamp actual) {
        return actual.timestamp().filter(this.expected::matches).isPresent();
    }

    @Override
    protected void describeMismatchSafely(
        final WithTimestamp actual, final Description description
    ) {
        final Optional<Long> time = actual.timestamp();
        if (time.isPresent()) {
            description.appendText("timestamp: ");
            this.expected.describeMismatch(time.get(), description);
        } else {
            description.appendText("timestamp was missing");
        }
    }
}
