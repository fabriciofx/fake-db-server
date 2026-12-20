/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.Url;
import org.cactoos.Text;
import org.cactoos.iterable.Mapped;

/**
 * JDBC URL.
 *
 * <p>The opening goes before the first parameter of the URL and the separator
 * goes before each of the others.</p>
 *
 * @since 0.0.1
 */
public final class JdbcUrl implements Url {

    /**
     * Base URL.
     */
    private final Text base;

    /**
     * Opening of the parameters.
     */
    private final String opening;

    /**
     * Separator of the parameters.
     */
    private final String separator;

    /**
     * Parameters.
     */
    private final Iterable<Param<?>> params;

    /**
     * Ctor.
     *
     * @param base Base URL
     * @param opening Opening of the parameters
     * @param separator Separator of the parameters
     * @param params Parameters
     */
    public JdbcUrl(
        final Text base,
        final String opening,
        final String separator,
        final Iterable<? extends Param<?>> params
    ) {
        this.base = base;
        this.opening = opening;
        this.separator = separator;
        this.params = new Mapped<>(param -> param, params);
    }

    @Override
    public Iterable<Param<?>> params() {
        return this.params;
    }

    @Override
    public String asString() throws Exception {
        final StringBuilder builder = new StringBuilder(this.base.asString());
        for (final Param<?> param : this.params) {
            if (builder.indexOf(this.opening) < 0) {
                builder.append(this.opening);
            } else {
                builder.append(this.separator);
            }
            builder.append(param.asString());
        }
        return builder.toString();
    }
}
