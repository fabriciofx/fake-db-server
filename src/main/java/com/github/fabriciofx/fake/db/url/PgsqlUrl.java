/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.Url;
import org.cactoos.Text;
import org.cactoos.iterable.IterableOf;
import org.cactoos.text.FormattedText;

/**
 * PostgreSQL JDBC URL.
 *
 * @since 0.0.3
 * @checkstyle ParameterNumberCheck (500 lines)
 */
public final class PgsqlUrl implements Url {

    /**
     * Origin URL.
     */
    private final Text origin;

    /**
     * Ctor.
     *
     * @param hostname Server hostname or IPv4 Address
     * @param port Server port
     * @param dbname Database name
     * @param params Parameters
     */
    public PgsqlUrl(
        final String hostname,
        final int port,
        final String dbname,
        final Param... params
    ) {
        this(hostname, port, dbname, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param hostname Server hostname or IPv4 Address
     * @param port Server port
     * @param dbname Database name
     * @param params Parameters
     */
    public PgsqlUrl(
        final String hostname,
        final int port,
        final String dbname,
        final Iterable<Param> params
    ) {
        this(
            new FormattedText(
                "jdbc:postgresql://%s:%d/%s",
                hostname,
                port,
                dbname
            ),
            params
        );
    }

    /**
     * Ctor.
     *
     * @param origin Origin URL
     * @param params Parameters
     */
    public PgsqlUrl(final Text origin, final Param... params) {
        this(origin, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param origin Origin URL
     * @param params Parameters
     */
    public PgsqlUrl(final Text origin, final Iterable<Param> params) {
        this.origin = new UrlWithParams(origin, "?", "&", params);
    }

    @Override
    public String asString() throws Exception {
        return this.origin.asString();
    }
}
