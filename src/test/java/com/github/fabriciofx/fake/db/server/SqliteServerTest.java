/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server;

import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.script.DelayedScript;
import com.github.fabriciofx.fake.db.script.SqlScript;
import com.github.fabriciofx.fake.db.source.SqliteSource;
import com.github.fabriciofx.fake.db.text.Distinct;
import com.github.fabriciofx.fake.db.text.Drifting;
import com.github.fabriciofx.fake.db.text.Rows;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import org.cactoos.list.ListOf;
import org.cactoos.text.Joined;
import org.cactoos.text.Randomized;
import org.cactoos.text.TextOf;
import org.hamcrest.core.IsEqual;
import org.hamcrest.core.IsNot;
import org.hamcrest.core.IsSame;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.HasValue;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.IsTrue;
import org.llorllale.cactoos.matchers.Throws;

/**
 * Tests for {@link SqliteServer}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.2
 * @checkstyle NestedTryDepthCheck (500 lines)
 */
final class SqliteServerTest {

    @Test
    void answersQueryWithoutScript() throws Exception {
        try (Server<Source> server = new SqliteServer()) {
            server.start();
            new Assertion<>(
                "SQLite server cannot answer a query",
                new Rows(
                    server.resource(),
                    "SELECT 'umbu', 13 * 47"
                ),
                new IsText("umbu:611")
            ).affirm();
        }
    }

    @Test
    void appliesScriptOnStart() throws Exception {
        try (
            Server<Source> server = new SqliteServer(
                new SqlScript(
                    new Joined(
                        " ",
                        "CREATE TABLE frog (id INT, name VARCHAR(30));",
                        "INSERT INTO frog VALUES (94, 'pererecá'), (15, 'sapó')"
                    )
                )
            )
        ) {
            server.start();
            new Assertion<>(
                "SQLite server cannot apply the script on start",
                new Rows(
                    server.resource(),
                    "SELECT id, name FROM frog ORDER BY id"
                ),
                new IsText("15:sapó|94:pererecá")
            ).affirm();
        }
    }

    @Test
    void isolatesDatabaseFromOtherServers() throws Exception {
        try (
            Server<Source> first = new SqliteServer(
                new SqlScript(new TextOf("CREATE TABLE gruta (fundo INT)"))
            );
            Server<Source> second = new SqliteServer()
        ) {
            first.start();
            second.start();
            new Assertion<>(
                "SQLite server shared its database with another server",
                () -> new Rows(
                    second.resource(),
                    "SELECT fundo FROM gruta"
                ).asString(),
                new Throws<>(SQLException.class)
            ).affirm();
        }
    }

    @Test
    void discardsDataAfterStop() throws Exception {
        try (
            Server<Source> server = new SqliteServer(
                new SqlScript(new TextOf("CREATE TABLE trovão (força INT)"))
            )
        ) {
            server.start();
            server.stop();
            new Assertion<>(
                "SQLite server kept its data after stop",
                () -> new Rows(
                    server.resource(),
                    "SELECT força FROM trovão"
                ).asString(),
                new Throws<>(SQLException.class)
            ).affirm();
        }
    }

    @Test
    void discardsDataAfterClose() throws Exception {
        final Source source;
        try (
            Server<Source> server = new SqliteServer(
                new SqlScript(new TextOf("CREATE TABLE brisa (rumo INT)"))
            )
        ) {
            server.start();
            source = server.resource();
        }
        new Assertion<>(
            "SQLite server kept its data after close",
            () -> new Rows(source, "SELECT rumo FROM brisa").asString(),
            new Throws<>(SQLException.class)
        ).affirm();
    }

    @Test
    void readsRowsInsertedThroughConnection() throws Exception {
        try (
            Server<Source> server = new SqliteServer(
                new SqlScript(
                    new TextOf("CREATE TABLE lenda (nome TEXT, ano INTEGER)")
                )
            )
        ) {
            server.start();
            final Source source = server.resource();
            try (Connection connection = source.getConnection()) {
                try (
                    PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO lenda VALUES (?, ?)"
                    )
                ) {
                    insert.setString(1, "Curupira");
                    insert.setInt(2, 1560);
                    insert.execute();
                }
            }
            new Assertion<>(
                "SQLite server cannot read rows inserted through a connection",
                new Rows(source, "SELECT nome, ano FROM lenda"),
                new IsText("Curupira:1560")
            ).affirm();
        }
    }

    @Test
    void providesSameDatabaseOnEachResource() throws Exception {
        try (
            Server<Source> server = new SqliteServer(
                new SqlScript(
                    new Joined(
                        " ",
                        "CREATE TABLE capivara (code VARCHAR(36), weight INT);",
                        "INSERT INTO capivara VALUES",
                        "(hex(randomblob(16)), 733),",
                        "(hex(randomblob(16)), 58)"
                    )
                )
            )
        ) {
            server.start();
            final Source first = server.resource();
            final Source second = server.resource();
            final String query =
                "SELECT code, weight FROM capivara ORDER BY weight";
            new Assertion<>(
                "SQLite server gave another database to the second resource",
                new ListOf<>(
                    second.url().asString(),
                    new Rows(second, query).asString()
                ),
                new IsEqual<>(
                    new ListOf<>(
                        first.url().asString(),
                        new Rows(first, query).asString()
                    )
                )
            ).affirm();
        }
    }

    @Test
    void createsSourceOnEachResource() throws Exception {
        try (
            Server<Source> server = new SqliteServer(
                new SqlScript(new TextOf("CREATE TABLE tucano (bico INT)"))
            )
        ) {
            new Assertion<>(
                "SQLite server reused the source of a previous resource",
                server.resource(),
                new IsNot<>(new IsSame<>(server.resource()))
            ).affirm();
        }
    }

    @Test
    void isNotAliveBeforeStart() throws Exception {
        try (Server<Source> server = new SqliteServer()) {
            new Assertion<>(
                "SQLite server is alive before start",
                server.alive(),
                new IsEqual<>(false)
            ).affirm();
        }
    }

    @Test
    void isAliveAfterStart() throws Exception {
        try (Server<Source> server = new SqliteServer()) {
            server.start();
            new Assertion<>(
                "SQLite server is not alive after start",
                server.alive(),
                new IsTrue()
            ).affirm();
        }
    }

    @Test
    void isNotAliveAfterStop() throws Exception {
        try (Server<Source> server = new SqliteServer()) {
            server.start();
            server.stop();
            new Assertion<>(
                "SQLite server is alive after stop",
                server.alive(),
                new IsEqual<>(false)
            ).affirm();
        }
    }

    @Test
    void isNotAliveAfterClose() throws Exception {
        final Server<Source> server = new SqliteServer();
        server.start();
        server.close();
        new Assertion<>(
            "SQLite server is alive after close",
            server.alive(),
            new IsEqual<>(false)
        ).affirm();
    }

    @Test
    void isNotAliveWhenScriptFails() throws Exception {
        try (
            Server<Source> server = new SqliteServer(
                new SqlScript(
                    new TextOf("INSERT INTO ausente VALUES ('boitatá')")
                )
            )
        ) {
            new Assertion<>(
                "SQLite server is alive after its script failed",
                () -> {
                    boolean alive = true;
                    try {
                        server.start();
                    } catch (final SQLException ex) {
                        alive = server.alive();
                    }
                    return alive;
                },
                new HasValue<>(false)
            ).affirm();
        }
    }

    @Test
    void startsAgainAfterStop() throws Exception {
        try (
            Server<Source> server = new SqliteServer(
                new SqlScript(
                    new TextOf("CREATE TABLE ipê AS SELECT 'roxo' AS flor")
                )
            )
        ) {
            server.start();
            server.stop();
            server.start();
            new Assertion<>(
                "SQLite server cannot start again after stop",
                new Rows(server.resource(), "SELECT flor FROM ipê"),
                new IsText("roxo")
            ).affirm();
        }
    }

    @Test
    void appliesScriptOnGivenDatabase() throws Exception {
        try (
            Server<Source> server = new SqliteServer(
                new TextOf("pomar"),
                new SqlScript(
                    new TextOf("CREATE TABLE flor AS SELECT 'ipê' AS nome")
                )
            )
        ) {
            server.start();
            new Assertion<>(
                "Sqlite server cannot apply the script on the given database",
                new Rows(
                    new SqliteSource(new TextOf("pomar")),
                    "SELECT nome FROM flor"
                ),
                new IsText("ipê")
            ).affirm();
        }
    }

    @Test
    void keepsDatabaseWhoseNameChangesOnEachRead() throws Exception {
        try (
            Server<Source> server = new SqliteServer(
                new Randomized(21, 's', 'u', 'r', 'i', 'k'),
                new SqlScript(
                    new Joined(
                        " ",
                        "CREATE TABLE sucuri (metros INT);",
                        "INSERT INTO sucuri VALUES (9)"
                    )
                )
            )
        ) {
            server.start();
            new Assertion<>(
                "SQLite server lost its database when its name changed",
                new Rows(server.resource(), "SELECT metros FROM sucuri"),
                new IsText("9")
            ).affirm();
        }
    }

    @Test
    void givesSameDatabaseToConcurrentResources() {
        final Server<Source> server = new SqliteServer(
            new Drifting(40L),
            new SqlScript(new TextOf("CREATE TABLE tatu (casco INT)"))
        );
        new Assertion<>(
            "SQLite server gave different databases to concurrent resources",
            new Distinct(() -> server.resource().url().asString(), 12),
            new HasValue<>(1)
        ).affirm();
    }

    @Test
    void appliesScriptOnceForConcurrentStarts() throws Exception {
        try (
            Server<Source> server = new SqliteServer(
                new DelayedScript(
                    new SqlScript(
                        new Joined(
                            " ",
                            "CREATE TABLE IF NOT EXISTS jabuti (anos INT);",
                            "INSERT INTO jabuti VALUES (88)"
                        )
                    ),
                    40L
                )
            )
        ) {
            new Distinct(
                () -> {
                    server.start();
                    return "iniciado";
                },
                9
            ).value();
            new Assertion<>(
                "SQLite server applied the script twice for concurrent starts",
                new Rows(server.resource(), "SELECT COUNT(*) FROM jabuti"),
                new IsText("1")
            ).affirm();
        }
    }
}
