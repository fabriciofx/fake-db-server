/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server;

import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.script.SqlScript;
import com.github.fabriciofx.fake.db.text.Rows;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.cactoos.iterable.Mapped;
import org.cactoos.list.ListOf;
import org.cactoos.text.Joined;
import org.cactoos.text.TextOf;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;
import org.llorllale.cactoos.matchers.IsTrue;

/**
 * Tests for {@link Servers}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class ServersTest {

    @Test
    void providesResourcesOfStartedServers() throws Exception {
        try (
            Server<Iterable<Source>> servers = new Servers<>(
                new H2Server(
                    new SqlScript(
                        new TextOf("CREATE TABLE rio AS SELECT 'Tietê' AS nome")
                    )
                ),
                new H2Server(
                    new SqlScript(
                        new TextOf(
                            "CREATE TABLE rio AS SELECT 'Japurá' AS nome"
                        )
                    )
                )
            )
        ) {
            servers.start();
            new Assertion<>(
                "Servers cannot provide the resources of started servers",
                new Joined(
                    new TextOf("|"),
                    new Mapped<>(
                        source -> new Rows(source, "SELECT nome FROM rio"),
                        servers.resource()
                    )
                ),
                new IsText("Tietê|Japurá")
            ).affirm();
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
                        throw new IllegalStateException(
                            "Stop of brokén failed"
                        );
                    }
                ),
                new StubServer("saudável", () -> events.add("stopped"))
            ).close();
        } catch (final IOException ex) {
            events.add("failed");
        }
        new Assertion<>(
            "Servers cannot stop the remaining servers after a failure",
            events,
            new IsEqual<>(new ListOf<>("stopped", "failed"))
        ).affirm();
    }

    @Test
    void reportsEveryStopFailure() {
        final List<String> failures = new ArrayList<>(1);
        try {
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
            ).close();
        } catch (final IOException ex) {
            failures.add(ex.getSuppressed()[0].getMessage());
        }
        new Assertion<>(
            "Servers lost the failure of the second server",
            failures,
            new IsEqual<>(new ListOf<>("Stop of açaí failed"))
        ).affirm();
    }

    @Test
    void stopsServerRemovedFromGivenList() throws Exception {
        final List<String> events = new ArrayList<>(1);
        final List<Server<String>> origin = new ArrayList<>(1);
        origin.add(new StubServer("cupuaçu", () -> events.add("stopped")));
        final Servers<String> servers = new Servers<>(origin);
        origin.clear();
        servers.close();
        new Assertion<>(
            "Servers cannot stop a server removed from the given list",
            events,
            new IsEqual<>(new ListOf<>("stopped"))
        ).affirm();
    }

    @Test
    void startsServersOnlyOnce() throws Exception {
        try (
            Server<Iterable<Source>> servers = new Servers<>(
                new H2Server(
                    new SqlScript(
                        new TextOf(
                            "CREATE TABLE lago AS SELECT 'Paranoá' AS nome"
                        )
                    )
                )
            )
        ) {
            servers.start();
            servers.start();
            new Assertion<>(
                "Servers cannot be started twice",
                new Joined(
                    new TextOf("|"),
                    new Mapped<>(
                        source -> new Rows(source, "SELECT nome FROM lago"),
                        servers.resource()
                    )
                ),
                new IsText("Paranoá")
            ).affirm();
        }
    }

    @Test
    void isAliveWhenAllServersAre() throws Exception {
        try (
            Server<Iterable<Source>> servers = new Servers<>(
                new H2Server(),
                new H2Server()
            )
        ) {
            servers.start();
            new Assertion<>(
                "Servers are not alive after all servers started",
                servers.alive(),
                new IsTrue()
            ).affirm();
        }
    }

    @Test
    void isNotAliveWhenOneServerIsNot() throws Exception {
        final Server<Source> started = new H2Server();
        try (
            Server<Iterable<Source>> servers = new Servers<>(
                started,
                new H2Server()
            )
        ) {
            started.start();
            new Assertion<>(
                "Servers are alive although one server is not",
                servers.alive(),
                new IsEqual<>(false)
            ).affirm();
        }
    }
}
