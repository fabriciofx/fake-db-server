/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.text;

import org.cactoos.text.TextOf;
import org.hamcrest.core.IsEqual;
import org.hamcrest.core.IsNot;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.HasValue;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.MatchesRegex;

/**
 * Tests for {@link RandomName}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class RandomNameTest {

    @Test
    void buildsNameWithFiveCharacters() throws Exception {
        new Assertion<>(
            "RandomName cannot build a name with five characters",
            new RandomName().asString().length(),
            new IsEqual<>(5)
        ).affirm();
    }

    @Test
    void buildsNameWithLowercaseLettersOnly() {
        new Assertion<>(
            "RandomName built a name with characters other than lowercase letters",
            new RandomName(),
            new MatchesRegex("[a-z]+")
        ).affirm();
    }

    @Test
    void buildsDistinctNames() throws Exception {
        new Assertion<>(
            "RandomName built the same name twice",
            new RandomName(),
            new IsNot<>(new IsText(new RandomName().asString()))
        ).affirm();
    }

    @Test
    void usesGivenText() {
        new Assertion<>(
            "RandomName cannot use the given text as name",
            new RandomName(new TextOf("qz8_vbt")),
            new IsText("qz8_vbt")
        ).affirm();
    }

    @Test
    void keepsSameNameOnEveryRead() throws Exception {
        final RandomName name = new RandomName();
        new Assertion<>(
            "RandomName changed its name between two reads",
            name,
            new IsText(name.asString())
        ).affirm();
    }

    @Test
    void givesSameNameToConcurrentReaders() {
        new Assertion<>(
            "RandomName gave different names to concurrent readers",
            new Distinct(new RandomName(new Drifting(40L)), 9),
            new HasValue<>(1)
        ).affirm();
    }
}
