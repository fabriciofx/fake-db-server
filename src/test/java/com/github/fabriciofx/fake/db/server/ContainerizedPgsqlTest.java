/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server;

import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.script.SqlScript;
import com.github.fabriciofx.fake.db.text.Rows;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import org.cactoos.text.Joined;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * Tests for {@link ContainerizedPgsql}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 * @checkstyle NestedTryDepthCheck (500 lines)
 */
@Timeout(value = 5L, unit = TimeUnit.MINUTES)
final class ContainerizedPgsqlTest {

    @Test
    void answersQueryWithoutScript() throws Exception {
        try (Server<DataSource> server = new ContainerizedPgsql()) {
            server.start();
            Assertions.assertEquals(
                "açaí:391",
                new Rows(
                    server.resource(),
                    "SELECT 'açaí', 17 * 23"
                ).asString(),
                "PostgreSQL server cannot answer a query"
            );
        }
    }

    @Test
    void runsScriptOnStart() throws Exception {
        try (
            Server<DataSource> server = new ContainerizedPgsql(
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
            Assertions.assertEquals(
                "19:curió|83:sabiá",
                new Rows(
                    server.resource(),
                    "SELECT id, name FROM bird ORDER BY id"
                ).asString(),
                "PostgreSQL server cannot run the script on start"
            );
        }
    }

    @Test
    void refusesConnectionAfterStop() throws Exception {
        try (Server<DataSource> server = new ContainerizedPgsql()) {
            server.start();
            final DataSource source = server.resource();
            server.stop();
            Assertions.assertThrows(
                SQLException.class,
                () -> new Rows(source, "SELECT 'órfão'").asString(),
                "PostgreSQL server accepted a connection after stop"
            );
        }
    }

    @Test
    void refusesConnectionAfterClose() throws Exception {
        final DataSource source;
        try (Server<DataSource> server = new ContainerizedPgsql()) {
            server.start();
            source = server.resource();
        }
        Assertions.assertThrows(
            SQLException.class,
            () -> new Rows(source, "SELECT 'fantasma'").asString(),
            "PostgreSQL server accepted a connection after close"
        );
    }

    @Test
    void readsRowsInsertedThroughConnection() throws Exception {
        try (
            Server<DataSource> server = new ContainerizedPgsql(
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
            final DataSource source = server.resource();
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
            Assertions.assertEquals(
                new Joined(
                    "|",
                    "1:John Wick:1980-08-15:Boulevard Street, 34:f:13456.00",
                    "2:Adam Park:1985-07-09:Sunset Place, 14:t:12345.00"
                ).asString(),
                new Rows(
                    source,
                    "SELECT * FROM employee ORDER BY id"
                ).asString(),
                "PostgreSQL server cannot read rows inserted through a connection"
            );
        }
    }
}
