/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.text;

import org.hamcrest.core.IsNot;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;

/**
 * Tests for {@link Drifting}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 */
final class DriftingTest {

    @Test
    void givesNewValueOnEachRead() throws Exception {
        final Drifting text = new Drifting(3L);
        new Assertion<>(
            "Drifting gave the same value twice",
            text,
            new IsNot<>(new IsText(text.asString()))
        ).affirm();
    }
}
