/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.source;

import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link MysqlUrl}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 */
final class MysqlUrlTest {

    @Test
    void addsDefaultsToUrlWithoutParameters() throws Exception {
        Assertions.assertEquals(
            "jdbc:mysql://vm3:4091/frota?useSSL=false&useTimezone=true&serverTimezone=UTC",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm3:4091/frota")
            ).asString(),
            "MysqlUrl cannot add the defaults to a URL without parameters"
        );
    }

    @Test
    void addsDefaultsAfterUnrelatedParameters() throws Exception {
        Assertions.assertEquals(
            "jdbc:mysql://vm8:5127/safra?connectTimeout=731&useSSL=false&useTimezone=true&serverTimezone=UTC",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm8:5127/safra?connectTimeout=731")
            ).asString(),
            "MysqlUrl cannot add the defaults after unrelated parameters"
        );
    }

    @Test
    void addsDefaultsWhenDatabaseIsNamedAfterParameter() throws Exception {
        Assertions.assertEquals(
            "jdbc:mysql://vm5:6203/useSSL?useSSL=false&useTimezone=true&serverTimezone=UTC",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm5:6203/useSSL")
            ).asString(),
            "MysqlUrl confused the database name with a parameter"
        );
    }

    @Test
    void keepsUrlWithSslConfigured() throws Exception {
        Assertions.assertEquals(
            "jdbc:mysql://vm2:3719/adega?useSSL=true",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm2:3719/adega?useSSL=true")
            ).asString(),
            "MysqlUrl changed a URL that configures SSL"
        );
    }

    @Test
    void keepsUrlWithTimezoneUseConfigured() throws Exception {
        Assertions.assertEquals(
            "jdbc:mysql://vm6:4483/horta?useTimezone=false",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm6:4483/horta?useTimezone=false")
            ).asString(),
            "MysqlUrl changed a URL that configures the use of time zone"
        );
    }

    @Test
    void keepsUrlWithServerTimezoneConfigured() throws Exception {
        Assertions.assertEquals(
            "jdbc:mysql://vm9:5871/uva?maxRows=12&serverTimezone=America/Recife",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm9:5871/uva?maxRows=12&serverTimezone=America/Recife")
            ).asString(),
            "MysqlUrl changed a URL that configures the server time zone"
        );
    }
}
