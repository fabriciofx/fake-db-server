/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.Url;
import com.github.fabriciofx.fake.db.param.SqliteParam;
import java.nio.file.Path;
import org.cactoos.Text;
import org.cactoos.iterable.IterableOf;
import org.cactoos.text.FormattedText;

/**
 * SQLite JDBC URL.
 *
 * <p>When built from a path, it addresses a database stored in a file, which
 * SQLite creates when missing.</p>
 *
 * @since 0.0.2
 */
public final class SqliteUrl implements Url {

    /**
     * JDBC URL.
     */
    private final Url url;

    /**
     * Ctor.
     *
     * @param file Path of the database file
     * @param params Parameters
     */
    public SqliteUrl(final Path file, final SqliteParam<?>... params) {
        this(file, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param file Path of the database file
     * @param params Parameters
     */
    public SqliteUrl(
        final Path file,
        final Iterable<? extends SqliteParam<?>> params
    ) {
        this(
            new FormattedText("jdbc:sqlite:%s", file.toAbsolutePath().toUri()),
            params
        );
    }

    /**
     * Ctor.
     *
     * @param base Base URL
     * @param params Parameters
     */
    public SqliteUrl(final Text base, final SqliteParam<?>... params) {
        this(base, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param base Base URL
     * @param params Parameters
     */
    public SqliteUrl(
        final Text base,
        final Iterable<? extends SqliteParam<?>> params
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
