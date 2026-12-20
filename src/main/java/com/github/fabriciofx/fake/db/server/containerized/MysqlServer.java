/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server.containerized;

import com.github.fabriciofx.fake.db.Script;
import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.script.EmptyScript;
import com.github.fabriciofx.fake.db.source.MysqlSource;
import com.github.fabriciofx.fake.db.url.MysqlUrl;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import org.cactoos.Scalar;
import org.cactoos.scalar.Solid;
import org.cactoos.scalar.Unchecked;
import org.cactoos.text.TextOf;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Containerized MySQL server, for unit testing.
 *
 * @since 0.0.1
 */
public final class MysqlServer implements Server<Source> {

    /**
     * The container.
     */
    private final Unchecked<MySQLContainer> scalar;

    /**
     * SQL Script to initialize the database.
     */
    private final Script<Source> script;

    /**
     * Whether the server is alive.
     */
    private final AtomicBoolean alive;

    /**
     * Ctor.
     */
    public MysqlServer() {
        this(new EmptyScript());
    }

    /**
     * Ctor.
     *
     * @param script SQL Script to initialize the database
     */
    public MysqlServer(final Script<Source> script) {
        this(
            () -> new MySQLContainer(
                DockerImageName
                    .parse("mysql/mysql-server:latest")
                    .asCompatibleSubstituteFor("mysql")
            ),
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
    public MysqlServer(
        final Scalar<? extends MySQLContainer> container,
        final Script<Source> script
    ) {
        this.scalar = new Unchecked<>(new Solid<>(container));
        this.script = script;
        this.alive = new AtomicBoolean(false);
    }

    @Override
    public void start() throws Exception {
        this.scalar.value().start();
        this.script.apply(this.resource());
        this.alive.set(true);
    }

    @Override
    public void stop() throws Exception {
        this.scalar.value().stop();
        this.alive.set(false);
    }

    @Override
    public Source resource() throws Exception {
        return new MysqlSource(
            new MysqlUrl(
                new TextOf(this.scalar.value().getJdbcUrl())
            ),
            this.scalar.value().getUsername(),
            this.scalar.value().getPassword()
        );
    }

    @Override
    public boolean alive() {
        return this.alive.get();
    }

    @Override
    public void close() throws IOException {
        this.scalar.value().close();
        this.alive.set(false);
    }
}
