/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db;

import com.github.fabriciofx.fake.db.script.SqlScript;
import com.github.fabriciofx.fake.db.server.MemH2Server;
import com.github.fabriciofx.fake.db.text.Rows;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.cactoos.iterable.Mapped;
import org.cactoos.list.ListOf;
import org.cactoos.text.Joined;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Servers}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 */
final class ServersTest {

    @Test
    void providesResourcesOfStartedServers() throws Exception {
        try (
            Servers<DataSource> servers = new Servers<>(
                new MemH2Server(
                    new SqlScript(
                        new TextOf("CREATE TABLE rio AS SELECT 'Tietê' AS nome")
                    )
                ),
                new MemH2Server(
                    new SqlScript(
                        new TextOf("CREATE TABLE rio AS SELECT 'Japurá' AS nome")
                    )
                )
            )
        ) {
            Assertions.assertEquals(
                "Tietê|Japurá",
                new Joined(
                    new TextOf("|"),
                    new Mapped<>(
                        source -> new Rows(source, "SELECT nome FROM rio"),
                        servers.resources()
                    )
                ).asString(),
                "Servers cannot provide the resources of started servers"
            );
        }
    }

    @Test
    void stopsRemainingServersWhenOneFails() {
        final List<String> events = new ArrayList<>(2);
        try {
            new Servers<>(
                new StubServer(
                    "brokén",
                    () -> {
                        throw new IllegalStateException("Stop of brokén failed");
                    }
                ),
                new StubServer("saudável", () -> events.add("stopped"))
            ).close();
        } catch (final IOException ex) {
            events.add("failed");
        }
        Assertions.assertEquals(
            new ListOf<>("stopped", "failed"),
            events,
            "Servers cannot stop the remaining servers after a failure"
        );
    }

    @Test
    void reportsEveryStopFailure() {
        Assertions.assertEquals(
            "Stop of açaí failed",
            Assertions.assertThrows(
                IOException.class,
                new Servers<>(
                    new StubServer(
                        "maçã",
                        () -> {
                            throw new IllegalStateException("Stop of maçã failed");
                        }
                    ),
                    new StubServer(
                        "açaí",
                        () -> {
                            throw new IllegalStateException("Stop of açaí failed");
                        }
                    )
                )::close,
                "Servers closed silently despite failures"
            ).getSuppressed()[0].getMessage(),
            "Servers lost the failure of the second server"
        );
    }
}
