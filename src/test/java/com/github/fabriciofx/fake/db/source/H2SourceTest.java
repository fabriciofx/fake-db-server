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
import org.cactoos.text.Joined;
import org.cactoos.text.Randomized;
import org.cactoos.text.TextOf;
import org.h2.Driver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;

/**
 * Tests for {@link H2Source}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class H2SourceTest {

    @Test
    void usesSchemaNamedAfterDatabase() {
        new Assertion<>(
            "H2Source cannot use a schema named after the database",
            new Rows(
                new H2Source("vereda"),
                "SELECT CURRENT_SCHEMA"
            ),
            new IsText("VEREDA")
        ).affirm();
    }

    @Test
    void connectsToGivenUrl() {
        new Assertion<>(
            "H2Source cannot connect to the given URL",
            new Rows(
                new H2Source(
                    new H2Url(
                        new Joined(
                            "\\;",
                            "jdbc:h2:mem:;INIT=CREATE SCHEMA grota",
                            "SET SCHEMA grota"
                        )
                    )
                ),
                "SELECT CURRENT_SCHEMA"
            ),
            new IsText("GROTA")
        ).affirm();
    }

    @Test
    void connectsWhenParamReplacesDefault() {
        new Assertion<>(
            "H2Source cannot connect when a parameter replaces a default",
            new Rows(
                new H2Source(
                    new MemH2Url(
                        "pantanal",
                        new H2Param<>(
                            "INIT",
                            String.join(
                                ";",
                                "CREATE SCHEMA IF NOT EXISTS mangue",
                                "SET SCHEMA mangue"
                            )
                        )
                    )
                ),
                "SELECT CURRENT_SCHEMA"
            ),
            new IsText("MANGUE")
        ).affirm();
    }

    @Test
    void keepsDataInFile(@TempDir final Path dir) throws Exception {
        final Path file = dir.resolve("represa");
        new SqlScript(
            new TextOf("CREATE TABLE peixe AS SELECT 'dourado' AS nome")
        ).apply(new H2Source(new H2Url(file)));
        new Assertion<>(
            "H2Source cannot keep data in a file between connections",
            new Rows(
                new H2Source(new H2Url(file)),
                "SELECT nome FROM peixe"
            ),
            new IsText("dourado")
        ).affirm();
    }

    @Test
    void usesInMemoryDatabaseByDefault() {
        new Assertion<>(
            "H2Source cannot use an in-memory database by default",
            new H2Source("chapada").url(),
            new IsText(new MemH2Url("chapada"))
        ).affirm();
    }

    @Test
    void usesDatabaseGivenAsText() {
        new Assertion<>(
            "H2Source cannot use a database given as text",
            new H2Source(new TextOf("caatinga")).url(),
            new IsText(new MemH2Url("caatinga"))
        ).affirm();
    }

    @Test
    void usesDatabaseGivenAsTextWithGivenDriver() {
        new Assertion<>(
            "H2Source cannot use a database text with the given driver",
            new H2Source(new Driver(), new TextOf("brejo")).url(),
            new IsText(new MemH2Url("brejo"))
        ).affirm();
    }

    @Test
    void connectsToDatabaseWhoseNameChangesOnEachRead() {
        new Assertion<>(
            "H2Source cannot connect to a database whose name changes",
            new Rows(
                new H2Source(new Randomized(17, 'c', 'h', 'v', 'u', 'm')),
                "SELECT 61 * 3"
            ),
            new IsText("183")
        ).affirm();
    }
}
