/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.param;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link PgsqlParam}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 */
final class PgsqlParamTest {

    @Test
    void joinsNameAndValue() throws Exception {
        Assertions.assertEquals(
            "loginTimeout=47",
            new PgsqlParam("loginTimeout", "47").asString(),
            "PgsqlParam cannot join its name and value"
        );
    }

    @Test
    void encodesValue() throws Exception {
        Assertions.assertEquals(
            "ApplicationName=caf%C3%A9%26p%C3%A3o",
            new PgsqlParam("ApplicationName", "café&pão").asString(),
            "PgsqlParam cannot encode its value"
        );
    }

    @Test
    void refusesUnknownName() {
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> new PgsqlParam("jangada", "7").asString(),
            "PgsqlParam accepted a name unknown by PostgreSQL"
        );
    }

    @Test
    void refusesValueOutOfChoices() {
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> new PgsqlParam("sslmode", "talvez").asString(),
            "PgsqlParam accepted a value out of the choices"
        );
    }
}
