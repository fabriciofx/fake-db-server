/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.Url;
import com.github.fabriciofx.fake.db.param.H2Param;
import org.cactoos.Text;
import org.cactoos.iterable.Filtered;
import org.cactoos.iterable.IterableOf;
import org.cactoos.iterable.Joined;
import org.cactoos.text.FormattedText;

/**
 * H2 JDBC URL.
 *
 * <p>When built from a database name, it addresses an in-memory database
 * that outlives its connections and has a schema with the same name. Each of
 * these defaults gives way to a parameter with the same name.</p>
 *
 * @since 0.0.3
 */
public final class H2Url implements Url {

    /**
     * Origin URL.
     */
    private final Text origin;

    /**
     * Ctor.
     *
     * @param dbname Database name
     * @param params Parameters
     */
    public H2Url(final String dbname, final Param... params) {
        this(dbname, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param dbname Database name
     * @param params Parameters
     */
    public H2Url(final String dbname, final Iterable<Param> params) {
        this(
            new FormattedText("jdbc:h2:mem:%s", dbname),
            new Joined<Param>(
                new Filtered<>(
                    preset -> !new Filtered<>(
                        param -> param.name().equalsIgnoreCase(preset.name()),
                        params
                    ).iterator().hasNext(),
                    new IterableOf<Param>(
                        new H2Param("DB_CLOSE_DELAY", "-1"),
                        new H2Param(
                            "INIT",
                            String.format(
                                "CREATE SCHEMA IF NOT EXISTS %s;SET SCHEMA %s",
                                dbname,
                                dbname
                            )
                        )
                    )
                ),
                params
            )
        );
    }

    /**
     * Ctor.
     *
     * @param origin Origin URL
     * @param params Parameters
     */
    public H2Url(final Text origin, final Param... params) {
        this(origin, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param origin Origin URL
     * @param params Parameters
     */
    public H2Url(final Text origin, final Iterable<Param> params) {
        this.origin = new UrlWithParams(origin, ";", ";", params);
    }

    @Override
    public String asString() throws Exception {
        return this.origin.asString();
    }
}
