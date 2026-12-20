/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.source;

import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.Url;
import com.github.fabriciofx.fake.db.url.PgsqlUrl;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;
import org.cactoos.Text;
import org.cactoos.scalar.Solid;
import org.cactoos.scalar.Unchecked;
import org.cactoos.text.Concatenated;
import org.cactoos.text.FormattedText;
import org.cactoos.text.TextOf;
import org.cactoos.text.UncheckedText;
import org.postgresql.ds.PGSimpleDataSource;

/**
 * PostgreSQL data source, for unit testing.
 *
 * @since 0.0.1
 * @checkstyle ParameterNumberCheck (500 lines)
 */
public final class PgsqlSource implements Source {

    /**
     * JDBC URL.
     */
    private final Url url;

    /**
     * Scalar.
     */
    private final Unchecked<PGSimpleDataSource> scalar;

    /**
     * The username.
     */
    private final Text username;

    /**
     * The user password.
     */
    private final Text password;

    /**
     * Ctor.
     *
     * @param database Database name
     * @param username Default username
     * @param password Default password
     */
    public PgsqlSource(
        final String database,
        final String username,
        final String password
    ) {
        this("localhost", database, username, password);
    }

    /**
     * Ctor.
     *
     * @param database Database name
     * @param username Default username
     * @param password Default password
     * @since 0.0.3
     */
    public PgsqlSource(
        final Text database,
        final Text username,
        final Text password
    ) {
        this(new TextOf("localhost"), database, username, password);
    }

    /**
     * Ctor.
     *
     * @param database Database name
     * @param username Default username
     * @param password Default password
     * @since 0.0.3
     */
    public PgsqlSource(
        final Text database,
        final String username,
        final String password
    ) {
        this(new PgsqlUrl("localhost", 5432, database), username, password);
    }

    /**
     * Ctor.
     *
     * @param hostname Server hostname or IPv4 Address
     * @param database Database name
     * @param username Default username
     * @param password Default password
     */
    public PgsqlSource(
        final String hostname,
        final String database,
        final String username,
        final String password
    ) {
        this(hostname, 5432, database, username, password);
    }

    /**
     * Ctor.
     *
     * @param hostname Server hostname or IPv4 Address
     * @param database Database name
     * @param username Default username
     * @param password Default password
     * @since 0.0.3
     */
    public PgsqlSource(
        final Text hostname,
        final Text database,
        final Text username,
        final Text password
    ) {
        this(hostname, 5432, database, username, password);
    }

    /**
     * Ctor.
     *
     * @param hostname Server hostname or IPv4 Address
     * @param port Server port
     * @param database Database name
     * @param username Default username
     * @param password Default password
     */
    public PgsqlSource(
        final String hostname,
        final int port,
        final String database,
        final String username,
        final String password
    ) {
        this(
            new PgsqlUrl(hostname, port, database),
            username,
            password
        );
    }

    /**
     * Ctor.
     *
     * @param hostname Server hostname or IPv4 Address
     * @param port Server port
     * @param database Database name
     * @param username Default username
     * @param password Default password
     * @since 0.0.3
     */
    public PgsqlSource(
        final Text hostname,
        final int port,
        final Text database,
        final Text username,
        final Text password
    ) {
        this(
            new PgsqlUrl(
                new Concatenated(
                    new TextOf("jdbc:postgresql://"),
                    hostname,
                    new FormattedText(":%d/", port),
                    database
                )
            ),
            username,
            password
        );
    }

    /**
     * Ctor.
     *
     * @param url JDBC url
     * @param username Default username
     * @param password Default password
     */
    public PgsqlSource(
        final PgsqlUrl url,
        final String username,
        final String password
    ) {
        this(url, new TextOf(username), new TextOf(password));
    }

    /**
     * Ctor.
     *
     * @param url JDBC url
     * @param username Default username
     * @param password Default password
     * @since 0.0.3
     */
    public PgsqlSource(
        final PgsqlUrl url,
        final Text username,
        final Text password
    ) {
        this.scalar = new Unchecked<>(
            new Solid<>(
                () -> {
                    final PGSimpleDataSource pds = new PGSimpleDataSource();
                    pds.setUrl(url.asString());
                    return pds;
                }
            )
        );
        this.url = url;
        this.username = username;
        this.password = password;
    }

    @Override
    public Url url() {
        return this.url;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return this.scalar.value().getConnection(
            new UncheckedText(this.username).asString(),
            new UncheckedText(this.password).asString()
        );
    }

    @Override
    public Connection getConnection(
        final String user,
        final String pass
    ) throws SQLException {
        return this.scalar.value().getConnection(user, pass);
    }

    @Override
    public PrintWriter getLogWriter() {
        return this.scalar.value().getLogWriter();
    }

    @Override
    public void setLogWriter(final PrintWriter writer) throws SQLException {
        this.scalar.value().setLogWriter(writer);
    }

    @Override
    public void setLoginTimeout(final int seconds) throws SQLException {
        this.scalar.value().setLoginTimeout(seconds);
    }

    @Override
    public int getLoginTimeout() {
        return this.scalar.value().getLoginTimeout();
    }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        return this.scalar.value().getParentLogger();
    }

    @Override
    public <T> T unwrap(final Class<T> iface) throws SQLException {
        return this.scalar.value().unwrap(iface);
    }

    @Override
    public boolean isWrapperFor(final Class<?> iface) throws SQLException {
        return this.scalar.value().isWrapperFor(iface);
    }
}
