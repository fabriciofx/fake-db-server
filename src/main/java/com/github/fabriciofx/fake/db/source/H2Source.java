/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */

package com.github.fabriciofx.fake.db.source;

import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.Url;
import com.github.fabriciofx.fake.db.url.H2Url;
import com.github.fabriciofx.fake.db.url.MemH2Url;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Logger;
import org.cactoos.Text;
import org.cactoos.text.UncheckedText;

/**
 * H2 data source, for unit testing.
 *
 * @since 0.0.1
 */
public final class H2Source implements Source {

    /**
     * JDBC URL.
     */
    private final Url url;

    /**
     * H2 driver.
     */
    private final Driver driver;

    /**
     * Public ctor.
     *
     * @param database Database name
     */
    public H2Source(final String database) {
        this(new MemH2Url(database));
    }

    /**
     * Public ctor.
     *
     * @param database Database name
     * @since 0.0.3
     */
    public H2Source(final Text database) {
        this(new MemH2Url(database));
    }

    /**
     * Public ctor.
     *
     * @param url JDBC URL
     */
    public H2Source(final H2Url url) {
        this(new org.h2.Driver(), url);
    }

    /**
     * Public ctor.
     *
     * @param url JDBC URL
     */
    public H2Source(final MemH2Url url) {
        this(new org.h2.Driver(), url);
    }

    /**
     * Public ctor.
     *
     * @param driver H2 Driver
     * @param database Database name
     */
    public H2Source(final Driver driver, final String database) {
        this(driver, new MemH2Url(database));
    }

    /**
     * Public ctor.
     *
     * @param driver H2 Driver
     * @param database Database name
     * @since 0.0.3
     */
    public H2Source(final Driver driver, final Text database) {
        this(driver, new MemH2Url(database));
    }

    /**
     * Public ctor.
     *
     * @param driver H2 Driver
     * @param url JDBC URL
     */
    public H2Source(final Driver driver, final H2Url url) {
        this(url, driver);
    }

    /**
     * Public ctor.
     *
     * @param driver H2 Driver
     * @param url JDBC URL
     */
    public H2Source(final Driver driver, final MemH2Url url) {
        this(url, driver);
    }

    /**
     * Ctor.
     *
     * @param url JDBC URL
     * @param driver H2 Driver
     */
    private H2Source(final Url url, final Driver driver) {
        this.url = url;
        this.driver = driver;
    }

    @Override
    public Url url() {
        return this.url;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return this.driver.connect(
            new UncheckedText(this.url).asString(),
            new Properties()
        );
    }

    @Override
    public Connection getConnection(
        final String username,
        final String password
    ) throws SQLException {
        final Properties properties = new Properties();
        properties.put("user", username);
        properties.put("password", password);
        return this.driver.connect(
            new UncheckedText(this.url).asString(),
            properties
        );
    }

    @Override
    public PrintWriter getLogWriter() {
        throw new UnsupportedOperationException("#getLogWriter()");
    }

    @Override
    public void setLogWriter(final PrintWriter writer) {
        throw new UnsupportedOperationException("#setLogWriter()");
    }

    @Override
    public void setLoginTimeout(final int seconds) {
        throw new UnsupportedOperationException("#setLoginTimeout()");
    }

    @Override
    public int getLoginTimeout() {
        throw new UnsupportedOperationException("#getLoginTimeout()");
    }

    @Override
    public Logger getParentLogger() {
        throw new UnsupportedOperationException("#getParentLogger()");
    }

    @Override
    public <T> T unwrap(final Class<T> iface) {
        throw new UnsupportedOperationException("#unwrap()");
    }

    @Override
    public boolean isWrapperFor(final Class<?> iface) {
        throw new UnsupportedOperationException("#isWrapperFor()");
    }
}
