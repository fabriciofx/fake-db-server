/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server;

import com.github.fabriciofx.fake.db.Server;
import java.sql.Connection;
import java.sql.Statement;
import javax.sql.DataSource;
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
    void mustStartAndStop() {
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
    void mustCheckConnection() throws Exception {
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
}
