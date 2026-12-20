/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.param.MysqlParam;
import org.cactoos.iterable.Mapped;
import org.cactoos.list.ListOf;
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
            "jdbc:mysql://vm3:4091/frota?useSSL=false&serverTimezone=UTC",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm3:4091/frota")
            ).asString(),
            "MysqlUrl cannot add the defaults to a URL without parameters"
        );
    }

    @Test
    void addsDefaultsAfterUnrelatedParameters() throws Exception {
        Assertions.assertEquals(
            "jdbc:mysql://vm8:5127/safra?connectTimeout=731&useSSL=false&serverTimezone=UTC",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm8:5127/safra?connectTimeout=731")
            ).asString(),
            "MysqlUrl cannot add the defaults after unrelated parameters"
        );
    }

    @Test
    void addsDefaultsWhenDatabaseIsNamedAfterParameter() throws Exception {
        Assertions.assertEquals(
            "jdbc:mysql://vm5:6203/useSSL?useSSL=false&serverTimezone=UTC",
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
    void keepsUrlWithServerTimezoneConfigured() throws Exception {
        Assertions.assertEquals(
            "jdbc:mysql://vm9:5871/uva?maxRows=12&serverTimezone=America/Recife",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm9:5871/uva?maxRows=12&serverTimezone=America/Recife")
            ).asString(),
            "MysqlUrl changed a URL that configures the server time zone"
        );
    }

    @Test
    void appendsParams() throws Exception {
        Assertions.assertEquals(
            "jdbc:mysql://vm4:3907/ilha?useSSL=true&connectTimeout=557",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm4:3907/ilha"),
                new MysqlParam("useSSL", "true"),
                new MysqlParam("connectTimeout", "557")
            ).asString(),
            "MysqlUrl cannot append the given parameters"
        );
    }

    @Test
    void appendsIterableOfParams() throws Exception {
        Assertions.assertEquals(
            "jdbc:mysql://vm7:4219/cais?useSSL=true&connectTimeout=683",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm7:4219/cais"),
                new ListOf<>(
                    new MysqlParam("useSSL", "true"),
                    new MysqlParam("connectTimeout", "683")
                )
            ).asString(),
            "MysqlUrl cannot append an iterable of parameters"
        );
    }

    @Test
    void listsGivenParams() {
        Assertions.assertIterableEquals(
            new ListOf<>(
                "useSSL=true",
                "connectTimeout=557"
            ),
            new Mapped<>(
                Param::asString,
                new MysqlUrl(
                    new TextOf("jdbc:mysql://vm6:4519/engenho"),
                    new MysqlParam("useSSL", "true"),
                    new MysqlParam("connectTimeout", "557")
                ).params()
            ),
            "MysqlUrl cannot list the given parameters"
        );
    }

    @Test
    void listsDefaultsAfterGivenParams() {
        Assertions.assertIterableEquals(
            new ListOf<>(
                "connectTimeout=859",
                "useSSL=false",
                "serverTimezone=UTC"
            ),
            new Mapped<>(
                Param::asString,
                new MysqlUrl(
                    new TextOf("jdbc:mysql://vm1:5309/sertao"),
                    new MysqlParam("connectTimeout", "859")
                ).params()
            ),
            "MysqlUrl cannot list the defaults after the given parameters"
        );
    }

    @Test
    void omitsDefaultsConfiguredInBaseUrl() {
        Assertions.assertIterableEquals(
            new ListOf<>("connectTimeout=271"),
            new Mapped<>(
                Param::asString,
                new MysqlUrl(
                    new TextOf("jdbc:mysql://vm5:4637/garoa?useSSL=true"),
                    new MysqlParam("connectTimeout", "271")
                ).params()
            ),
            "MysqlUrl listed the defaults though the base URL configures SSL"
        );
    }
}
