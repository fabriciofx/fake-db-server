/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.Url;
import org.cactoos.Text;
import org.cactoos.iterable.Mapped;
import org.cactoos.text.Sticky;
import org.cactoos.text.Synced;
import org.cactoos.text.TextOf;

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
    private final Text opening;

    /**
     * Separator of the parameters.
     */
    private final Text separator;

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
        this(base, new TextOf(opening), new TextOf(separator), params);
    }

    /**
     * Ctor.
     *
     * @param base Base URL
     * @param opening Opening of the parameters
     * @param separator Separator of the parameters
     * @param params Parameters
     * @since 0.0.3
     */
    public JdbcUrl(
        final Text base,
        final Text opening,
        final Text separator,
        final Iterable<? extends Param<?>> params
    ) {
        this.base = new Synced(new Sticky(base));
        this.opening = new Synced(new Sticky(opening));
        this.separator = new Synced(new Sticky(separator));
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
            if (builder.indexOf(this.opening.asString()) < 0) {
                builder.append(this.opening.asString());
            } else {
                builder.append(this.separator.asString());
            }
            builder.append(param.asString());
        }
        return builder.toString();
    }
}
