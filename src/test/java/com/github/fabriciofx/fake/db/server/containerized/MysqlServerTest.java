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
import java.sql.Statement;
import java.util.concurrent.atomic.AtomicInteger;
import org.cactoos.list.ListOf;
import org.cactoos.text.Joined;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.HasValue;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.IsTrue;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Tests for {@link MysqlServer}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 * @checkstyle NestedTryDepthCheck (500 lines)
 */
final class MysqlServerTest {

    @Test
    void startsAndStops() {
        new Assertion<>(
            "MySQL server cannot start and stop",
            () -> {
                try (Server<Source> server = new MysqlServer()) {
                    server.start();
                    server.stop();
                }
                return true;
            },
            new HasValue<>(true)
        ).affirm();
    }

    @Test
    void answersQueryWithoutScript() throws Exception {
        try (Server<Source> server = new MysqlServer()) {
            server.start();
            final Source source = server.resource();
            try (Connection connection = source.getConnection()) {
                try (Statement statement = connection.createStatement()) {
                    new Assertion<>(
                        "MySQL server cannot answer a query",
                        statement.execute("SELECT 1"),
                        new IsTrue()
                    ).affirm();
                }
            }
        }
    }

    @Test
    void readsRowsInsertedThroughConnection() throws Exception {
        try (
            Server<Source> server = new MysqlServer(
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
                "MySQL server cannot read rows inserted through a connection",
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
                            "Boulevard Street, 34:0:13456.00"
                        ),
                        "2:Adam Park:1985-07-09:Sunset Place, 14:1:12345.00"
                    )
                )
            ).affirm();
        }
    }

    @Test
    void providesSameDatabaseOnEachResource() throws Exception {
        try (
            Server<Source> server = new MysqlServer(
                new SqlScript(
                    new Joined(
                        " ",
                        "CREATE TABLE seal (code VARCHAR(36), weight INT);",
                        "INSERT INTO seal VALUES (UUID(), 619), (UUID(), 47)"
                    )
                )
            )
        ) {
            server.start();
            final Source first = server.resource();
            final Source second = server.resource();
            final String query =
                "SELECT code, weight FROM seal ORDER BY weight";
            new Assertion<>(
                "MySQL server gave another database to the second resource",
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
        try (Server<Source> server = new MysqlServer()) {
            new Assertion<>(
                "MySQL server is alive before start",
                server.alive(),
                new IsEqual<>(false)
            ).affirm();
        }
    }

    @Test
    void isAliveAfterStart() throws Exception {
        try (Server<Source> server = new MysqlServer()) {
            server.start();
            new Assertion<>(
                "MySQL server is not alive after start",
                server.alive(),
                new IsTrue()
            ).affirm();
        }
    }

    @Test
    void isNotAliveAfterStop() throws Exception {
        try (Server<Source> server = new MysqlServer()) {
            server.start();
            server.stop();
            new Assertion<>(
                "MySQL server is alive after stop",
                server.alive(),
                new IsEqual<>(false)
            ).affirm();
        }
    }

    @Test
    void isNotAliveAfterClose() throws Exception {
        final Server<Source> server = new MysqlServer();
        server.start();
        server.close();
        new Assertion<>(
            "MySQL server is alive after close",
            server.alive(),
            new IsEqual<>(false)
        ).affirm();
    }

    @Test
    void createsOneContainerForConcurrentClosers() throws Exception {
        final AtomicInteger containers = new AtomicInteger();
        final Server<Source> server = new MysqlServer(
            () -> {
                Thread.sleep(40L);
                containers.incrementAndGet();
                return new MySQLContainer(DockerImageName.parse("mysql:8.4"));
            },
            new EmptyScript()
        );
        new Distinct(
            () -> {
                server.close();
                return "fechado";
            },
            7
        ).value();
        new Assertion<>(
            "MySQL server created many containers for concurrent closers",
            containers.get(),
            new IsEqual<>(1)
        ).affirm();
    }

    @Test
    void appliesScriptOnceForConcurrentStarts() throws Exception {
        try (
            Server<Source> server = new MysqlServer(
                new SqlScript(
                    new Joined(
                        " ",
                        "CREATE TABLE IF NOT EXISTS onca (kg INT);",
                        "INSERT INTO onca VALUES (96)"
                    )
                )
            )
        ) {
            new Distinct(
                () -> {
                    server.start();
                    return "iniciado";
                },
                4,
                240L
            ).value();
            new Assertion<>(
                "MySQL server applied the script twice for concurrent starts",
                new Rows(server.resource(), "SELECT COUNT(*) FROM onca"),
                new IsText("1")
            ).affirm();
        }
    }
}
