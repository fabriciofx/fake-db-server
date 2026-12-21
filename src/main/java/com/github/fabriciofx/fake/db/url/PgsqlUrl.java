/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.Url;
import com.github.fabriciofx.fake.db.param.PgsqlParam;
import org.cactoos.Text;
import org.cactoos.iterable.IterableOf;
import org.cactoos.text.Concatenated;
import org.cactoos.text.FormattedText;
import org.cactoos.text.TextOf;

/**
 * PostgreSQL JDBC URL.
 *
 * @since 0.0.1
 * @checkstyle ParameterNumberCheck (500 lines)
 */
public final class PgsqlUrl implements Url {

    /**
     * JDBC URL.
     */
    private final Url url;

    /**
     * Ctor.
     *
     * @param hostname Server hostname or IPv4 Address
     * @param port Server port
     * @param database Database name
     * @param params Parameters
     */
    public PgsqlUrl(
        final String hostname,
        final int port,
        final String database,
        final PgsqlParam<?>... params
    ) {
        this(hostname, port, database, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param hostname Server hostname or IPv4 Address
     * @param port Server port
     * @param database Database name
     * @param params Parameters
     */
    public PgsqlUrl(
        final String hostname,
        final int port,
        final String database,
        final Iterable<? extends PgsqlParam<?>> params
    ) {
        this(hostname, port, new TextOf(database), params);
    }

    /**
     * Ctor.
     *
     * @param hostname Server hostname or IPv4 Address
     * @param port Server port
     * @param database Database name
     * @param params Parameters
     * @since 0.0.3
     */
    public PgsqlUrl(
        final String hostname,
        final int port,
        final Text database,
        final PgsqlParam<?>... params
    ) {
        this(hostname, port, database, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param hostname Server hostname or IPv4 Address
     * @param port Server port
     * @param database Database name
     * @param params Parameters
     * @since 0.0.3
     */
    public PgsqlUrl(
        final String hostname,
        final int port,
        final Text database,
        final Iterable<? extends PgsqlParam<?>> params
    ) {
        this(new TextOf(hostname), port, database, params);
    }

    /**
     * Ctor.
     *
     * @param hostname Server hostname or IPv4 Address
     * @param port Server port
     * @param database Database name
     * @param params Parameters
     * @since 0.0.3
     */
    public PgsqlUrl(
        final Text hostname,
        final int port,
        final Text database,
        final PgsqlParam<?>... params
    ) {
        this(hostname, port, database, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param hostname Server hostname or IPv4 Address
     * @param port Server port
     * @param database Database name
     * @param params Parameters
     * @since 0.0.3
     */
    public PgsqlUrl(
        final Text hostname,
        final int port,
        final Text database,
        final Iterable<? extends PgsqlParam<?>> params
    ) {
        this(
            new Concatenated(
                new TextOf("jdbc:postgresql://"),
                hostname,
                new FormattedText(":%d/", port),
                database
            ),
            params
        );
    }

    /**
     * Ctor.
     *
     * @param base Base URL
     * @param params Parameters
     */
    public PgsqlUrl(final Text base, final PgsqlParam<?>... params) {
        this(base, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param base Base URL
     * @param params Parameters
     */
    public PgsqlUrl(
        final Text base,
        final Iterable<? extends PgsqlParam<?>> params
    ) {
        this.url = new JdbcUrl(base, "?", "&", params);
    }

    @Override
    public Iterable<Param<?>> params() {
        return this.url.params();
    }

    @Override
    public String asString() throws Exception {
        return this.url.asString();
    }
}
