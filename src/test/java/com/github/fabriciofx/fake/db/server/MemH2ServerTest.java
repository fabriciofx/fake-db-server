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
import javax.sql.DataSource;
import org.cactoos.text.Joined;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link MemH2Server}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 * @checkstyle NestedTryDepthCheck (500 lines)
 */
final class MemH2ServerTest {

    @Test
    void answersQueryWithoutScript() throws Exception {
        try (Server<DataSource> server = new MemH2Server()) {
            server.start();
            Assertions.assertEquals(
                "cajá:437",
                new Rows(
                    server.resource(),
                    "SELECT 'cajá', 19 * 23"
                ).asString(),
                "H2 server cannot answer a query"
            );
        }
    }

    @Test
    void runsScriptOnStart() throws Exception {
        try (
            Server<DataSource> server = new MemH2Server(
                new SqlScript(
                    new Joined(
                        " ",
                        "CREATE TABLE fish (id INT, name VARCHAR(30));",
                        "INSERT INTO fish VALUES (71, 'pirarucú'), (28, 'tambaquí')"
                    )
                )
            )
        ) {
            server.start();
            Assertions.assertEquals(
                "28:tambaquí|71:pirarucú",
                new Rows(
                    server.resource(),
                    "SELECT id, name FROM fish ORDER BY id"
                ).asString(),
                "H2 server cannot run the script on start"
            );
        }
    }

    @Test
    void isolatesDatabaseFromOtherServers() throws Exception {
        try (
            Server<DataSource> first = new MemH2Server(
                new SqlScript(new TextOf("CREATE TABLE ilha (código INT)"))
            );
            Server<DataSource> second = new MemH2Server()
        ) {
            first.start();
            second.start();
            Assertions.assertThrows(
                SQLException.class,
                () -> new Rows(
                    second.resource(),
                    "SELECT código FROM ilha"
                ).asString(),
                "H2 server shared its database with another server"
            );
        }
    }

    @Test
    void discardsDataAfterStop() throws Exception {
        try (
            Server<DataSource> server = new MemH2Server(
                new SqlScript(new TextOf("CREATE TABLE nuvem (altura INT)"))
            )
        ) {
            server.start();
            server.stop();
            Assertions.assertThrows(
                SQLException.class,
                () -> new Rows(
                    server.resource(),
                    "SELECT altura FROM nuvem"
                ).asString(),
                "H2 server kept its data after stop"
            );
        }
    }

    @Test
    void discardsDataAfterClose() throws Exception {
        final DataSource source;
        try (
            Server<DataSource> server = new MemH2Server(
                new SqlScript(new TextOf("CREATE TABLE maré (nível INT)"))
            )
        ) {
            server.start();
            source = server.resource();
        }
        Assertions.assertThrows(
            SQLException.class,
            () -> new Rows(source, "SELECT nível FROM maré").asString(),
            "H2 server kept its data after close"
        );
    }

    @Test
    void readsRowsInsertedThroughConnection() throws Exception {
        try (
            Server<DataSource> server = new MemH2Server(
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
                    "1:John Wick:1980-08-15:Boulevard Street, 34:FALSE:13456.00",
                    "2:Adam Park:1985-07-09:Sunset Place, 14:TRUE:12345.00"
                ).asString(),
                new Rows(
                    source,
                    "SELECT * FROM employee ORDER BY id"
                ).asString(),
                "H2 server cannot read rows inserted through a connection"
            );
        }
    }
}
