/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Url;
import org.cactoos.Text;
import org.cactoos.text.FormattedText;

/**
 * PostgreSQL JDBC URL.
 *
 * @since 0.0.3
 */
public final class PgsqlUrl implements Url {

    /**
     * Origin URL.
     */
    private final Text origin;

    /**
     * Ctor.
     *
     * @param hostname Server hostname or IPv4 Address
     * @param port Server port
     * @param dbname Database name
     */
    public PgsqlUrl(
        final String hostname,
        final int port,
        final String dbname
    ) {
        this(
            new FormattedText(
                "jdbc:postgresql://%s:%d/%s",
                hostname,
                port,
                dbname
            )
        );
    }

    /**
     * Ctor.
     *
     * @param origin Origin URL
     */
    public PgsqlUrl(final Text origin) {
        this.origin = origin;
    }

    @Override
    public String asString() throws Exception {
        return this.origin.asString();
    }
}
