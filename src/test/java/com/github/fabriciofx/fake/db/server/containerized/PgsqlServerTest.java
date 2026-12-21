/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server.containerized;

import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.script.EmptyScript;
import com.github.fabriciofx.fake.db.script.SqlScript;
import com.github.fabriciofx.fake.db.text.Distinct;
import com.github.fabriciofx.fake.db.text.Rows;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.cactoos.list.ListOf;
import org.cactoos.text.Joined;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.IsTrue;
import org.llorllale.cactoos.matchers.Throws;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Tests for {@link PgsqlServer}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 * @checkstyle NestedTryDepthCheck (500 lines)
 */
@Timeout(value = 5L, unit = TimeUnit.MINUTES)
final class PgsqlServerTest {

    @Test
    void answersQueryWithoutScript() throws Exception {
        try (Server<Source> server = new PgsqlServer()) {
            server.start();
            new Assertion<>(
                "PostgreSQL server cannot answer a query",
                new Rows(
                    server.resource(),
                    "SELECT 'açaí', 17 * 23"
                ),
                new IsText("açaí:391")
            ).affirm();
        }
    }

    @Test
    void appliesScriptOnStart() throws Exception {
        try (
            Server<Source> server = new PgsqlServer(
                new SqlScript(
                    new Joined(
                        " ",
                        "CREATE TABLE bird (id INT, name VARCHAR(30));",
                        "INSERT INTO bird VALUES (83, 'sabiá'), (19, 'curió')"
                    )
                )
            )
        ) {
            server.start();
            new Assertion<>(
                "PostgreSQL server cannot apply the script on start",
                new Rows(
                    server.resource(),
                    "SELECT id, name FROM bird ORDER BY id"
                ),
                new IsText("19:curió|83:sabiá")
            ).affirm();
        }
    }

    @Test
    void refusesConnectionAfterStop() throws Exception {
        try (Server<Source> server = new PgsqlServer()) {
            server.start();
            final Source source = server.resource();
            server.stop();
            new Assertion<>(
                "PostgreSQL server accepted a connection after stop",
                () -> new Rows(source, "SELECT 'órfão'").asString(),
                new Throws<>(SQLException.class)
            ).affirm();
        }
    }

    @Test
    void refusesConnectionAfterClose() throws Exception {
        final Source source;
        try (Server<Source> server = new PgsqlServer()) {
            server.start();
            source = server.resource();
        }
        new Assertion<>(
            "PostgreSQL server accepted a connection after close",
            () -> new Rows(source, "SELECT 'fantasma'").asString(),
            new Throws<>(SQLException.class)
        ).affirm();
    }

    @Test
    void readsRowsInsertedThroughConnection() throws Exception {
        try (
            Server<Source> server = new PgsqlServer(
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
                "PostgreSQL server cannot read rows inserted by a connection",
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
                            "Boulevard Street, 34:f:13456.00"
                        ),
                        "2:Adam Park:1985-07-09:Sunset Place, 14:t:12345.00"
                    )
                )
            ).affirm();
        }
    }

    @Test
    void providesSameDatabaseOnEachResource() throws Exception {
        try (
            Server<Source> server = new PgsqlServer(
                new SqlScript(
                    new Joined(
                        " ",
                        "CREATE TABLE heron (code VARCHAR(36), weight INT);",
                        "INSERT INTO heron VALUES",
                        "(gen_random_uuid(), 733), (gen_random_uuid(), 58)"
                    )
                )
            )
        ) {
            server.start();
            final Source first = server.resource();
            final Source second = server.resource();
            final String query =
                "SELECT code, weight FROM heron ORDER BY weight";
            new Assertion<>(
                "PostgreSQL server gave another database to a second resource",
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
    void isNotAliveBeforeStart() throws Exception {
        try (Server<Source> server = new PgsqlServer()) {
            new Assertion<>(
                "PostgreSQL server is alive before start",
                server.alive(),
                new IsEqual<>(false)
            ).affirm();
        }
    }

    @Test
    void isAliveAfterStart() throws Exception {
        try (Server<Source> server = new PgsqlServer()) {
            server.start();
            new Assertion<>(
                "PostgreSQL server is not alive after start",
                server.alive(),
                new IsTrue()
            ).affirm();
        }
    }

    @Test
    void isNotAliveAfterStop() throws Exception {
        try (Server<Source> server = new PgsqlServer()) {
            server.start();
            server.stop();
            new Assertion<>(
                "PostgreSQL server is alive after stop",
                server.alive(),
                new IsEqual<>(false)
            ).affirm();
        }
    }

    @Test
    void isNotAliveAfterClose() throws Exception {
        final Server<Source> server = new PgsqlServer();
        server.start();
        server.close();
        new Assertion<>(
            "PostgreSQL server is alive after close",
            server.alive(),
            new IsEqual<>(false)
        ).affirm();
    }

    @Test
    void createsOneContainerForConcurrentClosers() throws Exception {
        final AtomicInteger containers = new AtomicInteger();
        final Server<Source> server = new PgsqlServer(
            () -> {
                Thread.sleep(40L);
                containers.incrementAndGet();
                return new PostgreSQLContainer("postgres:17");
            },
            new EmptyScript()
        );
        new Distinct(
            () -> {
                server.close();
                return "encerrado";
            },
            9
        ).value();
        new Assertion<>(
            "PostgreSQL server made many containers for concurrent closers",
            containers.get(),
            new IsEqual<>(1)
        ).affirm();
    }

    @Test
    void appliesScriptOnceForConcurrentStarts() throws Exception {
        try (
            Server<Source> server = new PgsqlServer(
                new SqlScript(
                    new Joined(
                        " ",
                        "CREATE TABLE IF NOT EXISTS anta (kg INT);",
                        "INSERT INTO anta VALUES (247)"
                    )
                )
            )
        ) {
            new Distinct(
                () -> {
                    server.start();
                    return "iniciado";
                },
                5,
                240L
            ).value();
            new Assertion<>(
                "PostgreSQL server ran the script twice for concurrent starts",
                new Rows(server.resource(), "SELECT COUNT(*) FROM anta"),
                new IsText("1")
            ).affirm();
        }
    }
}
