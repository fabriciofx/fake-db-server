/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server;

import com.github.fabriciofx.fake.db.Script;
import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.script.EmptyScript;
import com.github.fabriciofx.fake.db.source.SqliteSource;
import com.github.fabriciofx.fake.db.text.RandomName;
import java.io.IOException;
import java.sql.Connection;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import org.cactoos.Scalar;
import org.cactoos.Text;
import org.cactoos.scalar.Constant;
import org.cactoos.scalar.IoChecked;
import org.cactoos.scalar.Synced;
import org.cactoos.scalar.Unchecked;
import org.cactoos.text.Sticky;

/**
 * SQLite server, for unit testing.
 *
 * <p>Its database is in memory. As SQLite discards such a database when its
 * last connection is closed, the server keeps one open until it stops.</p>
 *
 * <p>Its starts and stops take turns. A start of a server that is alive does
 * nothing, so its script is applied once, and concurrent starts wait until the
 * first of them leaves the server ready.</p>
 *
 * @since 0.0.2
 */
public final class SqliteServer implements Server<Source> {

    /**
     * Database name.
     */
    private final Text database;

    /**
     * SQL Script to initialize the database.
     */
    private final Script<Source> script;

    /**
     * Open connections that preserve the database.
     */
    private final Queue<Connection> connections;

    /**
     * Whether the server is alive.
     */
    private final Scalar<AtomicBoolean> alive;

    /**
     * Ctor.
     */
    public SqliteServer() {
        this(new EmptyScript());
    }

    /**
     * Ctor.
     *
     * @param script SQL Script to initialize the database
     */
    public SqliteServer(final Script<Source> script) {
        this(new RandomName(), script);
    }

    /**
     * Ctor.
     *
     * @param database Database name
     * @param script SQL Script to initialize the database
     * @since 0.0.3
     */
    public SqliteServer(final Text database, final Script<Source> script) {
        this.database = new org.cactoos.text.Synced(new Sticky(database));
        this.script = script;
        this.connections = new ConcurrentLinkedQueue<>();
        this.alive = new Constant<>(new AtomicBoolean(false));
    }

    @Override
    public void start() throws Exception {
        new Synced<>(
            () -> {
                final AtomicBoolean state = this.alive.value();
                if (!state.get()) {
                    this.connections.add(this.resource().getConnection());
                    this.script.apply(this.resource());
                    state.set(true);
                }
                return state;
            },
            this.alive
        ).value();
    }

    @Override
    public void stop() throws IOException {
        new IoChecked<>(
            new Synced<>(
                () -> {
                    while (!this.connections.isEmpty()) {
                        this.connections.remove().close();
                    }
                    final AtomicBoolean state = this.alive.value();
                    state.set(false);
                    return state;
                },
                this.alive
            )
        ).value();
    }

    @Override
    public Source resource() throws Exception {
        return new SqliteSource(this.database);
    }

    @Override
    public boolean alive() {
        return new Unchecked<>(this.alive).value().get();
    }

    @Override
    public void close() throws IOException {
        this.stop();
    }
}
