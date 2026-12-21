/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.Url;
import com.github.fabriciofx.fake.db.param.SqliteParam;
import org.cactoos.Text;
import org.cactoos.iterable.IterableOf;
import org.cactoos.text.Concatenated;
import org.cactoos.text.TextOf;

/**
 * SQLite JDBC URL of an in-memory database.
 *
 * <p>The connections with the same database name share the same database,
 * which SQLite discards when the last of them is closed.</p>
 *
 * @since 0.0.2
 */
public final class MemSqliteUrl implements Url {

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
    public MemSqliteUrl(final String database, final SqliteParam<?>... params) {
        this(database, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param database Database name
     * @param params Parameters
     */
    public MemSqliteUrl(
        final String database,
        final Iterable<? extends SqliteParam<?>> params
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
    public MemSqliteUrl(final Text database, final SqliteParam<?>... params) {
        this(database, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param database Database name
     * @param params Parameters
     * @since 0.0.3
     */
    public MemSqliteUrl(
        final Text database,
        final Iterable<? extends SqliteParam<?>> params
    ) {
        this.url = new JdbcUrl(
            new Concatenated(
                new TextOf("jdbc:sqlite:file:"),
                database,
                new TextOf("?mode=memory&cache=shared")
            ),
            "?",
            "&",
            params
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
