/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server;

import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.script.SqlScript;
import com.github.fabriciofx.fake.db.text.Rows;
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
}
