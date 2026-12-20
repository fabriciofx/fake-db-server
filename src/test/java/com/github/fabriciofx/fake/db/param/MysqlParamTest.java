/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.param;

import com.mysql.cj.exceptions.CJException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link MysqlParam}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class MysqlParamTest {

    @Test
    void joinsNameAndValue() throws Exception {
        Assertions.assertEquals(
            "connectTimeout=4831",
            new MysqlParam("connectTimeout", "4831").asString(),
            "MysqlParam cannot join its name and value"
        );
    }

    @Test
    void encodesValue() throws Exception {
        Assertions.assertEquals(
            "sessionVariables=a%3D1%26b",
            new MysqlParam("sessionVariables", "a=1&b").asString(),
            "MysqlParam cannot encode its value"
        );
    }

    @Test
    void refusesUnknownName() {
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> new MysqlParam("jangada", "7").asString(),
            "MysqlParam accepted a name unknown by MySQL"
        );
    }

    @Test
    void refusesInvalidValue() {
        Assertions.assertThrows(
            CJException.class,
            () -> new MysqlParam("sslMode", "talvez").asString(),
            "MysqlParam accepted a value invalid for its name"
        );
    }
}
