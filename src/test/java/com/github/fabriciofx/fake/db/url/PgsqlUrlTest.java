/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link PgsqlUrl}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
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
}
