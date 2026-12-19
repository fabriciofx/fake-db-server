/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server;

import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.script.SqlScript;
import com.github.fabriciofx.fake.db.text.Rows;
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
}
