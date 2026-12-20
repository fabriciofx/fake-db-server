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

/**
 * MySQL JDBC URL with default SSL and time zone parameters.
 *
 * <p>The defaults are left out when the URL already has any of them.</p>
 *
 * @since 0.0.1
 */
public final class MysqlUrl implements Url {

    /**
     * JDBC URL.
     */
    private final Url url;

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
    public MysqlUrl(final Text base, final Iterable<? extends MysqlParam<?>> params) {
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
