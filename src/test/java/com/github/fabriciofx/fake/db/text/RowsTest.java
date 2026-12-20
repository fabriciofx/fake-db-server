/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.text;

import com.github.fabriciofx.fake.db.source.H2Source;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.Throws;

/**
 * Tests for {@link Rows}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class RowsTest {

    @Test
    void separatesColumnsByColon() throws Exception {
        new Assertion<>(
            "Rows cannot separate columns by a colon",
            new Rows(
                new H2Source(new RandomName().asString()),
                "SELECT 37, 'João', TRUE"
            ),
            new IsText("37:João:TRUE")
        ).affirm();
    }

    @Test
    void separatesRowsByVerticalBar() throws Exception {
        new Assertion<>(
            "Rows cannot separate rows by a vertical bar",
            new Rows(
                new H2Source(new RandomName().asString()),
                "VALUES ('pêra'), ('açaí'), ('maçã')"
            ),
            new IsText("pêra|açaí|maçã")
        ).affirm();
    }

    @Test
    void buildsEmptyTextWhenQueryFindsNothing() throws Exception {
        new Assertion<>(
            "Rows built a non-empty text for a query without results",
            new Rows(
                new H2Source(new RandomName().asString()),
                "SELECT 'ninguém' WHERE 1 = 0"
            ),
            new IsText("")
        ).affirm();
    }

    @Test
    void showsNullColumnAsText() throws Exception {
        new Assertion<>(
            "Rows cannot show a null column as text",
            new Rows(
                new H2Source(new RandomName().asString()),
                "SELECT 'São Luís', NULL"
            ),
            new IsText("São Luís:null")
        ).affirm();
    }

    @Test
    void failsWhenTableIsMissing() {
        new Assertion<>(
            "Rows accepted a query over a missing table",
            () -> new Rows(
                new H2Source(new RandomName().asString()),
                "SELECT côr FROM inexistente_83"
            ).asString(),
            new Throws<>(SQLException.class)
        ).affirm();
    }
}
