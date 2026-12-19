/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.source;

import com.github.fabriciofx.fake.db.param.H2Param;
import com.github.fabriciofx.fake.db.text.Rows;
import com.github.fabriciofx.fake.db.url.H2Url;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link H2Source}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 */
final class H2SourceTest {

    @Test
    void usesSchemaNamedAfterDatabase() throws Exception {
        Assertions.assertEquals(
            "VEREDA",
            new Rows(
                new H2Source("vereda"),
                "SELECT CURRENT_SCHEMA"
            ).asString(),
            "H2Source cannot use a schema named after the database"
        );
    }

    @Test
    void connectsToGivenUrl() throws Exception {
        Assertions.assertEquals(
            "GROTA",
            new Rows(
                new H2Source(
                    new H2Url(
                        new TextOf(
                            "jdbc:h2:mem:;INIT=CREATE SCHEMA grota\\;SET SCHEMA grota"
                        )
                    )
                ),
                "SELECT CURRENT_SCHEMA"
            ).asString(),
            "H2Source cannot connect to the given URL"
        );
    }

    @Test
    void connectsWhenParamReplacesDefault() throws Exception {
        Assertions.assertEquals(
            "MANGUE",
            new Rows(
                new H2Source(
                    new H2Url(
                        "pantanal",
                        new H2Param(
                            "INIT",
                            "CREATE SCHEMA mangue;SET SCHEMA mangue"
                        )
                    )
                ),
                "SELECT CURRENT_SCHEMA"
            ).asString(),
            "H2Source cannot connect when a parameter replaces a default"
        );
    }
}
