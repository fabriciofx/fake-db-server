/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.text;

import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.HasValue;

/**
 * Tests for {@link Distinct}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 */
final class DistinctTest {

    @Test
    void countsOneValueOfConstantText() {
        new Assertion<>(
            "Distinct counted more than one value of a constant text",
            new Distinct(new TextOf("ipê-roxo"), 6),
            new HasValue<>(1)
        ).affirm();
    }

    @Test
    void countsEveryValueOfChangingText() {
        new Assertion<>(
            "Distinct cannot count every value of a changing text",
            new Distinct(new Drifting(5L), 7),
            new HasValue<>(7)
        ).affirm();
    }

    @Test
    void waitsGivenTimeForSlowReaders() {
        new Assertion<>(
            "Distinct cannot wait the given time for slow readers",
            new Distinct(new Drifting(1_300L), 3, 4L),
            new HasValue<>(3)
        ).affirm();
    }
}
