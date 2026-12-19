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
import java.sql.Statement;
import javax.sql.DataSource;
import org.cactoos.text.Joined;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link ContainerizedMysql}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.2
 * @checkstyle NestedTryDepthCheck (500 lines)
 */
final class ContainerizedMysqlTest {

    @Test
    void startsAndStops() {
        Assertions.assertDoesNotThrow(
            () -> {
                try (Server<DataSource> server = new ContainerizedMysql()) {
                    server.start();
                    server.stop();
                }
            },
            "MySQL server cannot start and stop"
        );
    }

    @Test
    void answersQueryWithoutScript() throws Exception {
        try (Server<DataSource> server = new ContainerizedMysql()) {
            server.start();
            final DataSource source = server.resource();
            try (Connection connection = source.getConnection()) {
                try (Statement statement = connection.createStatement()) {
                    Assertions.assertTrue(
                        statement.execute("SELECT 1"),
                        "MySQL server cannot answer a query"
                    );
                }
            }
        }
    }

    @Test
    void readsRowsInsertedThroughConnection() throws Exception {
        try (
            Server<DataSource> server = new ContainerizedMysql(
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
                    "1:John Wick:1980-08-15:Boulevard Street, 34:0:13456.00",
                    "2:Adam Park:1985-07-09:Sunset Place, 14:1:12345.00"
                ).asString(),
                new Rows(
                    source,
                    "SELECT * FROM employee ORDER BY id"
                ).asString(),
                "MySQL server cannot read rows inserted through a connection"
            );
        }
    }
}
