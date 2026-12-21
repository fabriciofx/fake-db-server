/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server;

import com.github.fabriciofx.fake.db.Script;
import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.script.EmptyScript;
import com.github.fabriciofx.fake.db.source.H2Source;
import com.github.fabriciofx.fake.db.text.RandomName;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.concurrent.atomic.AtomicBoolean;
import org.cactoos.Scalar;
import org.cactoos.Text;
import org.cactoos.scalar.Constant;
import org.cactoos.scalar.Synced;
import org.cactoos.scalar.Unchecked;
import org.cactoos.text.Sticky;

/**
 * H2 server, for unit testing.
 *
 * <p>Its starts and stops take turns. A start of a server that is alive does
 * nothing, so its script is applied once, and concurrent starts wait until the
 * first of them leaves the server ready.</p>
 *
 * @since 0.0.1
 * @checkstyle IllegalCatchCheck (500 lines)
 */
@SuppressWarnings("PMD.AvoidCatchingGenericException")
public final class H2Server implements Server<Source> {

    /**
     * Database name.
     */
    private final Text database;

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
    public H2Server() {
        this(new EmptyScript());
    }

    /**
     * Ctor.
     *
     * @param script SqlScript to initialize the database
     */
    public H2Server(final Script<Source> script) {
        this(new RandomName(), script);
    }

    /**
     * Ctor.
     *
     * @param database Database name
     * @param script SqlScript to initialize the database
     * @since 0.0.3
     */
    public H2Server(final Text database, final Script<Source> script) {
        this.database = new org.cactoos.text.Synced(new Sticky(database));
        this.script = script;
        this.alive = new Constant<>(new AtomicBoolean(false));
    }

    @Override
    public void start() throws Exception {
        new Synced<>(
            () -> {
                final AtomicBoolean state = this.alive.value();
                if (!state.get()) {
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
                try (Connection connection = this.resource().getConnection()) {
                    try (
                        PreparedStatement shutdown = connection.prepareStatement(
                            "SHUTDOWN"
                        )
                    ) {
                        shutdown.execute();
                    }
                }
                final AtomicBoolean state = this.alive.value();
                state.set(false);
                return state;
            },
            this.alive
        ).value();
    }

    @Override
    public Source resource() throws Exception {
        return new H2Source(this.database);
    }

    @Override
    public boolean alive() {
        return new Unchecked<>(this.alive).value().get();
    }

    @Override
    public void close() throws IOException {
        try {
            this.stop();
        } catch (final Exception ex) {
            throw new IOException(ex);
        }
    }
}
