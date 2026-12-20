/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.Url;
import com.github.fabriciofx.fake.db.param.H2Param;
import java.nio.file.Path;
import org.cactoos.Text;
import org.cactoos.iterable.IterableOf;
import org.cactoos.text.FormattedText;

/**
 * H2 JDBC URL.
 *
 * <p>When built from a path, it addresses a database stored in a file, which
 * H2 creates when missing.</p>
 *
 * @since 0.0.1
 */
public final class H2Url implements Url {

    /**
     * JDBC URL.
     */
    private final Url url;

    /**
     * Ctor.
     *
     * @param file Path of the database file, without the H2 extension
     * @param params Parameters
     */
    public H2Url(final Path file, final H2Param<?>... params) {
        this(file, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param file Path of the database file, without the H2 extension
     * @param params Parameters
     */
    public H2Url(final Path file, final Iterable<? extends H2Param<?>> params) {
        this(
            new FormattedText("jdbc:h2:file:%s", file.toAbsolutePath()),
            params
        );
    }

    /**
     * Ctor.
     *
     * @param base Base URL
     * @param params Parameters
     */
    public H2Url(final Text base, final H2Param<?>... params) {
        this(base, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param base Base URL
     * @param params Parameters
     */
    public H2Url(final Text base, final Iterable<? extends H2Param<?>> params) {
        this.url = new JdbcUrl(base, ";", ";", params);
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
