/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.source;

import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.Url;
import com.github.fabriciofx.fake.db.url.MemSqliteUrl;
import com.github.fabriciofx.fake.db.url.SqliteUrl;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;
import org.cactoos.Text;
import org.cactoos.scalar.Solid;
import org.cactoos.scalar.Unchecked;
import org.sqlite.SQLiteDataSource;

/**
 * SQLite data source, for unit testing.
 *
 * @since 0.0.2
 */
public final class SqliteSource implements Source {

    /**
     * JDBC URL.
     */
    private final Url url;

    /**
     * Scalar.
     */
    private final Unchecked<SQLiteDataSource> scalar;

    /**
     * Ctor.
     *
     * @param database Name of the in-memory database
     */
    public SqliteSource(final String database) {
        this(new MemSqliteUrl(database));
    }

    /**
     * Ctor.
     *
     * @param database Name of the in-memory database
     * @since 0.0.3
     */
    public SqliteSource(final Text database) {
        this(new MemSqliteUrl(database));
    }

    /**
     * Ctor.
     *
     * @param url JDBC URL
     */
    public SqliteSource(final SqliteUrl url) {
        this(url, new SQLiteDataSource());
    }

    /**
     * Ctor.
     *
     * @param url JDBC URL
     */
    public SqliteSource(final MemSqliteUrl url) {
        this(url, new SQLiteDataSource());
    }

    /**
     * Ctor.
     *
     * @param url JDBC URL
     * @param origin Data source without URL
     */
    private SqliteSource(final Url url, final SQLiteDataSource origin) {
        this.url = url;
        this.scalar = new Unchecked<>(
            new Solid<>(
                () -> {
                    origin.setUrl(url.asString());
                    return origin;
                }
            )
        );
    }

    @Override
    public Url url() {
        return this.url;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return this.scalar.value().getConnection();
    }

    @Override
    public Connection getConnection(
        final String username,
        final String password
    ) throws SQLException {
        return this.scalar.value().getConnection(username, password);
    }

    @Override
    public PrintWriter getLogWriter() throws SQLException {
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
    public int getLoginTimeout() throws SQLException {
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
