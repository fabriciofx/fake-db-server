/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server;

import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.script.DelayedScript;
import com.github.fabriciofx.fake.db.script.SqlScript;
import com.github.fabriciofx.fake.db.source.H2Source;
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
 * Tests for {@link H2Server}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 * @checkstyle NestedTryDepthCheck (500 lines)
 */
final class H2ServerTest {

    @Test
    void answersQueryWithoutScript() throws Exception {
        try (Server<Source> server = new H2Server()) {
            server.start();
            new Assertion<>(
                "H2 server cannot answer a query",
                new Rows(
                    server.resource(),
                    "SELECT 'cajá', 19 * 23"
                ),
                new IsText("cajá:437")
            ).affirm();
        }
    }

    @Test
    void appliesScriptOnStart() throws Exception {
        try (
            Server<Source> server = new H2Server(
                new SqlScript(
                    new Joined(
                        " ",
                        "CREATE TABLE fish (id INT, name VARCHAR(30));",
                        "INSERT INTO fish VALUES",
                        "(71, 'pirarucú'), (28, 'tambaquí')"
                    )
                )
            )
        ) {
            server.start();
            new Assertion<>(
                "H2 server cannot apply the script on start",
                new Rows(
                    server.resource(),
                    "SELECT id, name FROM fish ORDER BY id"
                ),
                new IsText("28:tambaquí|71:pirarucú")
            ).affirm();
        }
    }

    @Test
    void isolatesDatabaseFromOtherServers() throws Exception {
        try (
            Server<Source> first = new H2Server(
                new SqlScript(new TextOf("CREATE TABLE ilha (código INT)"))
            );
            Server<Source> second = new H2Server()
        ) {
            first.start();
            second.start();
            new Assertion<>(
                "H2 server shared its database with another server",
                () -> new Rows(
                    second.resource(),
                    "SELECT código FROM ilha"
                ).asString(),
                new Throws<>(SQLException.class)
            ).affirm();
        }
    }

    @Test
    void discardsDataAfterStop() throws Exception {
        try (
            Server<Source> server = new H2Server(
                new SqlScript(new TextOf("CREATE TABLE nuvem (altura INT)"))
            )
        ) {
            server.start();
            server.stop();
            new Assertion<>(
                "H2 server kept its data after stop",
                () -> new Rows(
                    server.resource(),
                    "SELECT altura FROM nuvem"
                ).asString(),
                new Throws<>(SQLException.class)
            ).affirm();
        }
    }

    @Test
    void discardsDataAfterClose() throws Exception {
        final Source source;
        try (
            Server<Source> server = new H2Server(
                new SqlScript(new TextOf("CREATE TABLE maré (nível INT)"))
            )
        ) {
            server.start();
            source = server.resource();
        }
        new Assertion<>(
            "H2 server kept its data after close",
            () -> new Rows(source, "SELECT nível FROM maré").asString(),
            new Throws<>(SQLException.class)
        ).affirm();
    }

    @Test
    void readsRowsInsertedThroughConnection() throws Exception {
        try (
            Server<Source> server = new H2Server(
                new SqlScript(
                    new Joined(
                        " ",
                        "CREATE TABLE employee (id INT,",
                        "name VARCHAR(50), birthday DATE,",
                        "address VARCHAR(100),",
                        "married BOOLEAN, salary DECIMAL(20,2),",
                        "PRIMARY KEY (id))"
                    )
                )
            )
        ) {
            server.start();
            final Source source = server.resource();
            try (Connection connection = source.getConnection()) {
                try (
                    PreparedStatement insert = connection.prepareStatement(
                        new Joined(
                            " ",
                            "INSERT INTO employee",
                            "(id, name, birthday, address, married, salary)",
                            "VALUES (1, 'John Wick', '1980-08-15',",
                            "'Boulevard Street, 34', false, 13456.00),",
                            "(2, 'Adam Park', '1985-07-09',",
                            "'Sunset Place, 14', true, 12345.00)"
                        ).asString()
                    )
                ) {
                    insert.execute();
                }
            }
            new Assertion<>(
                "H2 server cannot read rows inserted through a connection",
                new Rows(
                    source,
                    "SELECT * FROM employee ORDER BY id"
                ),
                new IsText(
                    new Joined(
                        "|",
                        String.join(
                            ":",
                            "1:John Wick:1980-08-15",
                            "Boulevard Street, 34:FALSE:13456.00"
                        ),
                        "2:Adam Park:1985-07-09:Sunset Place, 14:TRUE:12345.00"
                    )
                )
            ).affirm();
        }
    }

    @Test
    void providesSameDatabaseOnEachResource() throws Exception {
        try (
            Server<Source> server = new H2Server(
                new SqlScript(
                    new Joined(
                        " ",
                        "CREATE TABLE otter (code VARCHAR(36), weight INT);",
                        "INSERT INTO otter VALUES",
                        "(RANDOM_UUID(), 841), (RANDOM_UUID(), 36)"
                    )
                )
            )
        ) {
            server.start();
            final Source first = server.resource();
            final Source second = server.resource();
            final String query =
                "SELECT code, weight FROM otter ORDER BY weight";
            new Assertion<>(
                "H2 server gave another database to the second resource",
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
            Server<Source> server = new H2Server(
                new SqlScript(new TextOf("CREATE TABLE sabiá (canto INT)"))
            )
        ) {
            new Assertion<>(
                "H2 server reused the source of a previous resource",
                server.resource(),
                new IsNot<>(new IsSame<>(server.resource()))
            ).affirm();
        }
    }

    @Test
    void isNotAliveBeforeStart() throws Exception {
        try (Server<Source> server = new H2Server()) {
            new Assertion<>(
                "H2 server is alive before start",
                server.alive(),
                new IsEqual<>(false)
            ).affirm();
        }
    }

    @Test
    void isAliveAfterStart() throws Exception {
        try (Server<Source> server = new H2Server()) {
            server.start();
            new Assertion<>(
                "H2 server is not alive after start",
                server.alive(),
                new IsTrue()
            ).affirm();
        }
    }

    @Test
    void isNotAliveAfterStop() throws Exception {
        try (Server<Source> server = new H2Server()) {
            server.start();
            server.stop();
            new Assertion<>(
                "H2 server is alive after stop",
                server.alive(),
                new IsEqual<>(false)
            ).affirm();
        }
    }

    @Test
    void isNotAliveAfterClose() throws Exception {
        final Server<Source> server = new H2Server();
        server.start();
        server.close();
        new Assertion<>(
            "H2 server is alive after close",
            server.alive(),
            new IsEqual<>(false)
        ).affirm();
    }

    @Test
    void isNotAliveWhenScriptFails() throws Exception {
        try (
            Server<Source> server = new H2Server(
                new SqlScript(
                    new TextOf("INSERT INTO inexistente VALUES ('pajé')")
                )
            )
        ) {
            new Assertion<>(
                "H2 server is alive after its script failed",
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
    void appliesScriptOnGivenDatabase() throws Exception {
        try (
            Server<Source> server = new H2Server(
                new TextOf("quintal"),
                new SqlScript(
                    new TextOf("CREATE TABLE fruta AS SELECT 'pitanga' AS nome")
                )
            )
        ) {
            server.start();
            new Assertion<>(
                "H2 server cannot apply the script on the given database",
                new Rows(
                    new H2Source(new TextOf("quintal")),
                    "SELECT nome FROM fruta"
                ),
                new IsText("pitanga")
            ).affirm();
        }
    }

    @Test
    void keepsDatabaseWhoseNameChangesOnEachRead() throws Exception {
        try (
            Server<Source> server = new H2Server(
                new Randomized(19, 'p', 'e', 'g', 'r', 'o'),
                new SqlScript(
                    new Joined(
                        " ",
                        "CREATE TABLE jacare (peso INT);",
                        "INSERT INTO jacare VALUES (412)"
                    )
                )
            )
        ) {
            server.start();
            new Assertion<>(
                "H2 server lost its database when the name changed on a read",
                new Rows(server.resource(), "SELECT peso FROM jacare"),
                new IsText("412")
            ).affirm();
        }
    }

    @Test
    void givesSameDatabaseToConcurrentResources() {
        final Server<Source> server = new H2Server(
            new Drifting(40L),
            new SqlScript(new TextOf("CREATE TABLE arara (cor VARCHAR(9))"))
        );
        new Assertion<>(
            "H2 server gave different databases to concurrent resources",
            new Distinct(() -> server.resource().url().asString(), 12),
            new HasValue<>(1)
        ).affirm();
    }

    @Test
    void appliesScriptOnceForConcurrentStarts() throws Exception {
        try (
            Server<Source> server = new H2Server(
                new DelayedScript(
                    new SqlScript(
                        new Joined(
                            " ",
                            "CREATE TABLE IF NOT EXISTS boto (n INT);",
                            "INSERT INTO boto VALUES (5)"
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
                8
            ).value();
            new Assertion<>(
                "H2 server applied the script twice for concurrent starts",
                new Rows(server.resource(), "SELECT COUNT(*) FROM boto"),
                new IsText("1")
            ).affirm();
        }
    }
}
