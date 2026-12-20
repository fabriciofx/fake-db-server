/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.text;

import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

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
        Assertions.assertEquals(
            5,
            new RandomName().asString().length(),
            "RandomName cannot build a name with five characters"
        );
    }

    @Test
    void buildsNameWithLowercaseLettersOnly() throws Exception {
        Assertions.assertTrue(
            new RandomName().asString().matches("[a-z]+"),
            "RandomName built a name with characters other than lowercase letters"
        );
    }

    @Test
    void buildsDistinctNames() throws Exception {
        Assertions.assertNotEquals(
            new RandomName().asString(),
            new RandomName().asString(),
            "RandomName built the same name twice"
        );
    }

    @Test
    void usesGivenText() throws Exception {
        Assertions.assertEquals(
            "qz8_vbt",
            new RandomName(new TextOf("qz8_vbt")).asString(),
            "RandomName cannot use the given text as name"
        );
    }
}
