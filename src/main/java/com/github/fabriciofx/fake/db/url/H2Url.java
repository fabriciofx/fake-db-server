/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Url;
import org.cactoos.Text;
import org.cactoos.text.FormattedText;
import org.cactoos.text.Joined;

/**
 * H2 JDBC URL.
 *
 * <p>When built from a database name, it addresses an in-memory database
 * that outlives its connections and has a schema with the same name.</p>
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
     */
    public H2Url(final String dbname) {
        this(
            new FormattedText(
                new Joined(
                    "",
                    "jdbc:h2:mem:%s;DB_CLOSE_DELAY=-1;",
                    "INIT=CREATE SCHEMA IF NOT EXISTS %s\\;SET SCHEMA %s"
                ),
                dbname,
                dbname,
                dbname
            )
        );
    }

    /**
     * Ctor.
     *
     * @param origin Origin URL
     */
    public H2Url(final Text origin) {
        this.origin = origin;
    }

    @Override
    public String asString() throws Exception {
        return this.origin.asString();
    }
}
