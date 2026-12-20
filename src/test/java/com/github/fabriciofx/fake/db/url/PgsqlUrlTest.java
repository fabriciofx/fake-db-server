/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.param.PgsqlParam;
import org.cactoos.iterable.Mapped;
import org.cactoos.list.ListOf;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link PgsqlUrl}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class PgsqlUrlTest {

    @Test
    void buildsUrlFromHostPortAndDatabase() throws Exception {
        Assertions.assertEquals(
            "jdbc:postgresql://vm7:6871/colheita",
            new PgsqlUrl("vm7", 6871, "colheita").asString(),
            "PgsqlUrl cannot build a URL from host, port and database"
        );
    }

    @Test
    void keepsGivenUrl() throws Exception {
        Assertions.assertEquals(
            "jdbc:postgresql://vm4:7093/moinho?loginTimeout=13&ssl=true",
            new PgsqlUrl(
                new TextOf("jdbc:postgresql://vm4:7093/moinho?loginTimeout=13&ssl=true")
            ).asString(),
            "PgsqlUrl changed the given URL"
        );
    }

    @Test
    void appendsParams() throws Exception {
        Assertions.assertEquals(
            "jdbc:postgresql://vm3:5903/serra?sslmode=disable&loginTimeout=29",
            new PgsqlUrl(
                "vm3", 5903, "serra",
                new PgsqlParam("sslmode", "disable"),
                new PgsqlParam("loginTimeout", "29")
            ).asString(),
            "PgsqlUrl cannot append the given parameters"
        );
    }

    @Test
    void appendsIterableOfParams() throws Exception {
        Assertions.assertEquals(
            "jdbc:postgresql://vm8:6317/vale?sslmode=allow&loginTimeout=31",
            new PgsqlUrl(
                "vm8", 6317, "vale",
                new ListOf<>(
                    new PgsqlParam("sslmode", "allow"),
                    new PgsqlParam("loginTimeout", "31")
                )
            ).asString(),
            "PgsqlUrl cannot append an iterable of parameters"
        );
    }

    @Test
    void appendsParamAfterExistingOnes() throws Exception {
        Assertions.assertEquals(
            "jdbc:postgresql://vm1:5519/foz?ssl=true&loginTimeout=37",
            new PgsqlUrl(
                new TextOf("jdbc:postgresql://vm1:5519/foz?ssl=true"),
                new PgsqlParam("loginTimeout", "37")
            ).asString(),
            "PgsqlUrl cannot append a parameter after the existing ones"
        );
    }

    @Test
    void listsGivenParams() {
        Assertions.assertIterableEquals(
            new ListOf<>(
                "sslmode=prefer",
                "loginTimeout=41"
            ),
            new Mapped<>(
                Param::asString,
                new PgsqlUrl(
                    "vm2", 6029, "outeiro",
                    new PgsqlParam("sslmode", "prefer"),
                    new PgsqlParam("loginTimeout", "41")
                ).params()
            ),
            "PgsqlUrl cannot list the given parameters"
        );
    }
}
