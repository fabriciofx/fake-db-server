/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.source;

import com.github.fabriciofx.fake.db.param.H2Param;
import com.github.fabriciofx.fake.db.script.SqlScript;
import com.github.fabriciofx.fake.db.text.Rows;
import com.github.fabriciofx.fake.db.url.H2Url;
import com.github.fabriciofx.fake.db.url.MemH2Url;
import java.nio.file.Path;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests for {@link H2Source}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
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
                    new MemH2Url(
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

    @Test
    void keepsDataInFile(@TempDir final Path dir) throws Exception {
        final Path file = dir.resolve("represa");
        new SqlScript(
            new TextOf("CREATE TABLE peixe AS SELECT 'dourado' AS nome")
        ).apply(new H2Source(new H2Url(file)));
        Assertions.assertEquals(
            "dourado",
            new Rows(
                new H2Source(new H2Url(file)),
                "SELECT nome FROM peixe"
            ).asString(),
            "H2Source cannot keep data in a file between connections"
        );
    }

    @Test
    void usesInMemoryDatabaseByDefault() throws Exception {
        Assertions.assertEquals(
            new MemH2Url("chapada").asString(),
            new H2Source("chapada").url().asString(),
            "H2Source cannot use an in-memory database by default"
        );
    }
}
