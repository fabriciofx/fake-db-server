/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.Url;
import com.github.fabriciofx.fake.db.param.MysqlParam;
import java.util.regex.Pattern;
import org.cactoos.Text;
import org.cactoos.iterable.Filtered;
import org.cactoos.iterable.IterableOf;
import org.cactoos.iterable.Joined;
import org.cactoos.text.Concatenated;
import org.cactoos.text.FormattedText;
import org.cactoos.text.Sticky;
import org.cactoos.text.Synced;
import org.cactoos.text.TextOf;

/**
 * MySQL JDBC URL with default SSL and time zone parameters.
 *
 * <p>The defaults are left out when the URL already has any of them.</p>
 *
 * @since 0.0.1
 * @checkstyle ParameterNumberCheck (500 lines)
 */
public final class MysqlUrl implements Url {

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
     * @since 0.0.3
     */
    public MysqlUrl(
        final String hostname,
        final int port,
        final String database,
        final MysqlParam<?>... params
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
    public MysqlUrl(
        final String hostname,
        final int port,
        final String database,
        final Iterable<? extends MysqlParam<?>> params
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
    public MysqlUrl(
        final String hostname,
        final int port,
        final Text database,
        final MysqlParam<?>... params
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
    public MysqlUrl(
        final String hostname,
        final int port,
        final Text database,
        final Iterable<? extends MysqlParam<?>> params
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
    public MysqlUrl(
        final Text hostname,
        final int port,
        final Text database,
        final MysqlParam<?>... params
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
    public MysqlUrl(
        final Text hostname,
        final int port,
        final Text database,
        final Iterable<? extends MysqlParam<?>> params
    ) {
        this(
            new Concatenated(
                new TextOf("jdbc:mysql://"),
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
    public MysqlUrl(final Text base, final MysqlParam<?>... params) {
        this(base, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param base Base URL
     * @param params Parameters
     */
    public MysqlUrl(
        final Text base,
        final Iterable<? extends MysqlParam<?>> params
    ) {
        this(new Synced(new Sticky(base)), params);
    }

    /**
     * Ctor.
     *
     * @param base Base URL, read only once, even by concurrent readers
     * @param params Parameters
     */
    private MysqlUrl(
        final Synced base,
        final Iterable<? extends MysqlParam<?>> params
    ) {
        this.url = new JdbcUrl(
            base,
            "?",
            "&",
            new Joined<Param<?>>(
                params,
                new Filtered<>(
                    preset -> !Pattern
                        .compile("[?&](useSSL|serverTimezone)=")
                        .matcher(new JdbcUrl(base, "?", "&", params).asString())
                        .find(),
                    new IterableOf<Param<?>>(
                        new MysqlParam<>("useSSL", false),
                        new MysqlParam<>("serverTimezone", "UTC")
                    )
                )
            )
        );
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
