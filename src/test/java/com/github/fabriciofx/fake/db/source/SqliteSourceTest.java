/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.source;

import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.param.SqliteParam;
import com.github.fabriciofx.fake.db.script.SqlScript;
import com.github.fabriciofx.fake.db.text.Rows;
import com.github.fabriciofx.fake.db.url.MemSqliteUrl;
import com.github.fabriciofx.fake.db.url.SqliteUrl;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.Throws;

/**
 * Tests for {@link SqliteSource}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.2
 */
final class SqliteSourceTest {

    @Test
    void usesInMemoryDatabaseByDefault() {
        new Assertion<>(
            "SqliteSource cannot use an in-memory database by default",
            new SqliteSource("chapada").url(),
            new IsText(new MemSqliteUrl("chapada"))
        ).affirm();
    }

    @Test
    void sharesInMemoryDatabaseWhileConnected() throws Exception {
        final Source source = new SqliteSource("vereda");
        try (Connection connection = source.getConnection()) {
            connection.setAutoCommit(true);
            new SqlScript(
                new TextOf("CREATE TABLE ave AS SELECT 'curió' AS nome")
            ).apply(source);
            new Assertion<>(
                "SqliteSource cannot share its in-memory database",
                new Rows(source, "SELECT nome FROM ave"),
                new IsText("curió")
            ).affirm();
        }
    }

    @Test
    void keepsDataInFile(@TempDir final Path dir) throws Exception {
        final Path file = dir.resolve("represa & açude #1.db");
        new SqlScript(
            new TextOf("CREATE TABLE peixe AS SELECT 'dourado' AS nome")
        ).apply(new SqliteSource(new SqliteUrl(file)));
        new Assertion<>(
            "SqliteSource cannot keep data in a file between connections",
            new Rows(
                new SqliteSource(new SqliteUrl(file)),
                "SELECT nome FROM peixe"
            ),
            new IsText("dourado")
        ).affirm();
    }

    @Test
    void connectsWithGivenParam() {
        new Assertion<>(
            "SqliteSource ignored a parameter of the given URL",
            new Rows(
                new SqliteSource(
                    new MemSqliteUrl(
                        "pantanal",
                        new SqliteParam<>("foreign_keys", true)
                    )
                ),
                "PRAGMA foreign_keys"
            ),
            new IsText("1")
        ).affirm();
    }

    @Test
    void refusesUrlOfAnotherDatabase() {
        new Assertion<>(
            "SqliteSource accepted the URL of another database",
            () -> new SqliteSource(
                new SqliteUrl(new TextOf("jdbc:h2:mem:grota"))
            ).getConnection(),
            new Throws<>(SQLException.class)
        ).affirm();
    }

    @Test
    void usesDatabaseGivenAsText() {
        new Assertion<>(
            "SqliteSource cannot use a database given as text",
            new SqliteSource(new TextOf("agreste")).url(),
            new IsText(new MemSqliteUrl("agreste"))
        ).affirm();
    }
}
