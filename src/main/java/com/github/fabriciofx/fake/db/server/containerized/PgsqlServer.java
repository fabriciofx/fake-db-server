/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server.containerized;

import com.github.fabriciofx.fake.db.Script;
import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.script.EmptyScript;
import com.github.fabriciofx.fake.db.source.PgsqlSource;
import com.github.fabriciofx.fake.db.url.PgsqlUrl;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import org.cactoos.Scalar;
import org.cactoos.scalar.Constant;
import org.cactoos.scalar.IoChecked;
import org.cactoos.scalar.Solid;
import org.cactoos.scalar.Synced;
import org.cactoos.scalar.Unchecked;
import org.cactoos.text.TextOf;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Containerized PostgreSQL server, for unit testing.
 *
 * <p>Its starts and stops take turns. A start of a server that is alive does
 * nothing, so its script is applied once, and concurrent starts wait until the
 * first of them leaves the server ready.</p>
 *
 * @since 0.0.1
 */
public final class PgsqlServer implements Server<Source> {

    /**
     * The container.
     */
    private final Unchecked<PostgreSQLContainer> scalar;

    /**
     * SQL Script to initialize the database.
     */
    private final Script<Source> script;

    /**
     * Whether the server is alive.
     */
    private final Scalar<AtomicBoolean> alive;

    /**
     * Ctor.
     */
    public PgsqlServer() {
        this(new EmptyScript());
    }

    /**
     * Ctor.
     *
     * @param script SQL Script to initialize the database
     */
    public PgsqlServer(final Script<Source> script) {
        this(
            () -> new PostgreSQLContainer("postgres:latest"),
            script
        );
    }

    /**
     * Ctor.
     *
     * @param container Container, created on its first use
     * @param script SQL Script to initialize the database
     * @since 0.0.4
     */
    public PgsqlServer(
        final Scalar<? extends PostgreSQLContainer> container,
        final Script<Source> script
    ) {
        this.scalar = new Unchecked<>(new Solid<>(container));
        this.script = script;
        this.alive = new Constant<>(new AtomicBoolean(false));
    }

    @Override
    public void start() throws Exception {
        new Synced<>(
            () -> {
                final AtomicBoolean state = this.alive.value();
                if (!state.get()) {
                    this.scalar.value().start();
                    this.script.apply(this.resource());
                    state.set(true);
                }
                return state;
            },
            this.alive
        ).value();
    }

    @Override
    public void stop() throws Exception {
        new Synced<>(
            () -> {
                this.scalar.value().stop();
                final AtomicBoolean state = this.alive.value();
                state.set(false);
                return state;
            },
            this.alive
        ).value();
    }

    @Override
    public Source resource() throws Exception {
        return new PgsqlSource(
            new PgsqlUrl(
                new TextOf(this.scalar.value().getJdbcUrl())
            ),
            this.scalar.value().getUsername(),
            this.scalar.value().getPassword()
        );
    }

    @Override
    public boolean alive() {
        return new Unchecked<>(this.alive).value().get();
    }

    @Override
    public void close() throws IOException {
        new IoChecked<>(
            new Synced<>(
                () -> {
                    this.scalar.value().close();
                    final AtomicBoolean state = this.alive.value();
                    state.set(false);
                    return state;
                },
                this.alive
            )
        ).value();
    }
}
