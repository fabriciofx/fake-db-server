/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.script;

import com.github.fabriciofx.fake.db.source.PgsqlSource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link EmptyScript}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class EmptyScriptTest {

    @Test
    void doesNotConnectToDataSource() {
        Assertions.assertDoesNotThrow(
            () -> new EmptyScript().apply(
                new PgsqlSource("qx7-nohost.invalid", 7, "kd_wp", "zr", "u3")
            ),
            "EmptyScript cannot be applied without connecting to the data source"
        );
    }

    @Test
    void rendersNoSql() throws Exception {
        Assertions.assertEquals(
            "",
            new EmptyScript().asString(),
            "EmptyScript rendered some SQL"
        );
    }
}
