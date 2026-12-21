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
import org.cactoos.text.Concatenated;
import org.cactoos.text.Sticky;
import org.cactoos.text.Synced;
import org.cactoos.text.TextOf;

/**
 * H2 JDBC URL of an in-memory database.
 *
 * <p>The database outlives its connections and has a schema with the same
 * name. Each of these defaults gives way to a parameter with the same
 * name.</p>
 *
 * @since 0.0.1
 */
public final class MemH2Url implements Url {

    /**
     * JDBC URL.
     */
    private final Url url;

    /**
     * Ctor.
     *
     * @param database Database name
     * @param params Parameters
     */
    public MemH2Url(final String database, final H2Param<?>... params) {
        this(database, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param database Database name
     * @param params Parameters
     */
    public MemH2Url(
        final String database,
        final Iterable<? extends H2Param<?>> params
    ) {
        this(new TextOf(database), params);
    }

    /**
     * Ctor.
     *
     * @param database Database name
     * @param params Parameters
     * @since 0.0.3
     */
    public MemH2Url(final Text database, final H2Param<?>... params) {
        this(database, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param database Database name
     * @param params Parameters
     * @since 0.0.3
     */
    public MemH2Url(
        final Text database,
        final Iterable<? extends H2Param<?>> params
    ) {
        this(new Synced(new Sticky(database)), params);
    }

    /**
     * Ctor.
     *
     * @param database Database name, read only once, even by concurrent readers
     * @param params Parameters
     */
    private MemH2Url(
        final Synced database,
        final Iterable<? extends H2Param<?>> params
    ) {
        this(
            new JdbcUrl(
                new Concatenated(new TextOf("jdbc:h2:mem:"), database),
                ";",
                ";",
                new Joined<Param<?>>(
                    new Filtered<>(
                        preset -> !new Filtered<>(
                            param -> param.name().equalsIgnoreCase(
                                preset.name()
                            ),
                            params
                        ).iterator().hasNext(),
                        new IterableOf<Param<?>>(
                            new H2Param<>("DB_CLOSE_DELAY", -1),
                            new H2Param<>(
                                "INIT",
                                new Concatenated(
                                    new TextOf("CREATE SCHEMA IF NOT EXISTS "),
                                    database,
                                    new TextOf(";SET SCHEMA "),
                                    database
                                )
                            )
                        )
                    ),
                    params
                )
            )
        );
    }

    /**
     * Ctor.
     *
     * @param url JDBC URL
     */
    private MemH2Url(final Url url) {
        this.url = url;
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
