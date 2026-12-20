/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.Url;
import com.github.fabriciofx.fake.db.param.SqliteParam;
import org.cactoos.iterable.IterableOf;
import org.cactoos.text.FormattedText;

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
    public MemSqliteUrl(final String database, final Iterable<? extends SqliteParam<?>> params) {
        this.url = new JdbcUrl(
            new FormattedText(
                "jdbc:sqlite:file:%s?mode=memory&cache=shared",
                database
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
