/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.Url;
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
     * @param file Path of the database file, without the H2 extension
     * @param params Parameters
     */
    public H2Url(final Path file, final Param... params) {
        this(file, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param file Path of the database file, without the H2 extension
     * @param params Parameters
     */
    public H2Url(final Path file, final Iterable<Param> params) {
        this(
            new FormattedText("jdbc:h2:file:%s", file.toAbsolutePath()),
            params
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
