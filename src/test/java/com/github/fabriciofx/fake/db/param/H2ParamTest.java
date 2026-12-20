/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.param;

import org.h2.message.DbException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link H2Param}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class H2ParamTest {

    @Test
    void joinsNameAndValue() throws Exception {
        Assertions.assertEquals(
            "MODE=PostgreSQL",
            new H2Param("MODE", "PostgreSQL").asString(),
            "H2Param cannot join its name and value"
        );
    }

    @Test
    void escapesSemicolonInValue() throws Exception {
        Assertions.assertEquals(
            "INIT=SET @a=1\\;SET @b=2",
            new H2Param("INIT", "SET @a=1;SET @b=2").asString(),
            "H2Param cannot escape a semicolon in its value"
        );
    }

    @Test
    void acceptsCipher() throws Exception {
        Assertions.assertEquals(
            "CIPHER",
            new H2Param("CIPHER", "AES").name(),
            "H2Param refused the cipher setting"
        );
    }

    @Test
    void refusesUnknownName() {
        Assertions.assertThrows(
            DbException.class,
            () -> new H2Param("JANGADA", "7").asString(),
            "H2Param accepted a name unknown by H2"
        );
    }
}
