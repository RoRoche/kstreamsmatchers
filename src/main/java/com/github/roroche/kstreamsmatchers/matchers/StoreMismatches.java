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

import java.util.NavigableSet;
import java.util.TreeSet;
import org.hamcrest.Description;
import org.hamcrest.SelfDescribing;
import org.hamcrest.StringDescription;

/**
 * A bounded sample local to one comparison, independent of store traversal order.
 *
 * @since 0.0.4
 */
final class StoreMismatches implements SelfDescribing {

    /**
     * Distinct examples in lexical order.
     */
    private final NavigableSet<String> examples;

    /**
     * Start a fresh comparison.
     */
    StoreMismatches() {
        this.examples = new TreeSet<>();
    }

    @Override
    public void describeTo(final Description description) {
        description.appendText(String.join("; ", this.examples));
    }

    /**
     * Keep at most three distinct examples.
     *
     * @param mismatch Description of one entry
     */
    @SuppressWarnings("allpublic")
    void add(final SelfDescribing mismatch) {
        this.examples.add(StringDescription.asString(mismatch));
        if (this.examples.size() > 3) {
            this.examples.pollLast();
        }
    }
}
