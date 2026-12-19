/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.text;

import com.github.fabriciofx.fake.db.source.MemH2Source;
import java.sql.SQLException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Rows}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 */
final class RowsTest {

    @Test
    void separatesColumnsByColon() throws Exception {
        Assertions.assertEquals(
            "37:João:TRUE",
            new Rows(
                new MemH2Source(new RandomName().asString()),
                "SELECT 37, 'João', TRUE"
            ).asString(),
            "Rows cannot separate columns by a colon"
        );
    }

    @Test
    void separatesRowsByVerticalBar() throws Exception {
        Assertions.assertEquals(
            "pêra|açaí|maçã",
            new Rows(
                new MemH2Source(new RandomName().asString()),
                "VALUES ('pêra'), ('açaí'), ('maçã')"
            ).asString(),
            "Rows cannot separate rows by a vertical bar"
        );
    }

    @Test
    void buildsEmptyTextWhenQueryFindsNothing() throws Exception {
        Assertions.assertEquals(
            "",
            new Rows(
                new MemH2Source(new RandomName().asString()),
                "SELECT 'ninguém' WHERE 1 = 0"
            ).asString(),
            "Rows built a non-empty text for a query without results"
        );
    }

    @Test
    void showsNullColumnAsText() throws Exception {
        Assertions.assertEquals(
            "São Luís:null",
            new Rows(
                new MemH2Source(new RandomName().asString()),
                "SELECT 'São Luís', NULL"
            ).asString(),
            "Rows cannot show a null column as text"
        );
    }

    @Test
    void failsWhenTableIsMissing() {
        Assertions.assertThrows(
            SQLException.class,
            () -> new Rows(
                new MemH2Source(new RandomName().asString()),
                "SELECT côr FROM inexistente_83"
            ).asString(),
            "Rows accepted a query over a missing table"
        );
    }
}
