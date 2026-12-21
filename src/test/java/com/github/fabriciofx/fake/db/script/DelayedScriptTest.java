/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.script;

import com.github.fabriciofx.fake.db.source.H2Source;
import com.github.fabriciofx.fake.db.text.RandomName;
import com.github.fabriciofx.fake.db.text.Rows;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;

/**
 * Tests for {@link DelayedScript}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.4
 */
final class DelayedScriptTest {

    @Test
    void appliesOriginAfterPause() throws Exception {
        final H2Source source = new H2Source(new RandomName());
        new DelayedScript(
            new SqlScript(
                new TextOf("CREATE TABLE ipe AS SELECT 'amarelo' AS cor")
            ),
            7L
        ).apply(source);
        new Assertion<>(
            "DelayedScript cannot apply its origin",
            new Rows(source, "SELECT cor FROM ipe"),
            new IsText("amarelo")
        ).affirm();
    }

    @Test
    void keepsCodeOfOrigin() {
        new Assertion<>(
            "DelayedScript cannot keep the code of its origin",
            new DelayedScript(new SqlScript(new TextOf("SELECT 83")), 2L),
            new IsText("SELECT 83")
        ).affirm();
    }
}
