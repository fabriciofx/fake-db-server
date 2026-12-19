/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server;

import com.github.fabriciofx.fake.db.Script;
import com.github.fabriciofx.fake.db.Server;
import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.script.EmptyScript;
import com.github.fabriciofx.fake.db.source.MysqlSource;
import com.github.fabriciofx.fake.db.url.MysqlUrl;
import java.io.IOException;
import javax.sql.DataSource;
import org.cactoos.scalar.Sticky;
import org.cactoos.scalar.Unchecked;
import org.cactoos.text.TextOf;
import org.testcontainers.containers.JdbcDatabaseContainer;
import org.testcontainers.mysql.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * MySQL server, for unit testing.
 *
 * @since 0.0.1
 */
public final class ContainerizedMysql implements Server<Source> {

    /**
     * The container.
     */
    private final Unchecked<JdbcDatabaseContainer<?>> container;

    /**
     * SQL Script to initialize the database.
     */
    private final Script<DataSource> script;

    /**
     * Ctor.
     */
    public ContainerizedMysql() {
        this(new EmptyScript());
    }

    /**
     * Ctor.
     *
     * @param script SQL Script to initialize the database
     */
    public ContainerizedMysql(final Script<DataSource> script) {
        this.container = new Unchecked<>(
            new Sticky<>(
                () -> new MySQLContainer(
                    DockerImageName
                        .parse("mysql/mysql-server:latest")
                        .asCompatibleSubstituteFor("mysql")
                )
            )
        );
        this.script = script;
    }

    @Override
    public void start() throws Exception {
        this.container.value().start();
        this.script.run(this.resource());
    }

    @Override
    public void stop() throws Exception {
        this.container.value().stop();
    }

    @Override
    public Source resource() throws Exception {
        return new MysqlSource(
            new MysqlUrl(
                new TextOf(this.container.value().getJdbcUrl())
            ),
            this.container.value().getUsername(),
            this.container.value().getPassword()
        );
    }

    @Override
    public void close() throws IOException {
        this.container.value().stop();
    }
}
