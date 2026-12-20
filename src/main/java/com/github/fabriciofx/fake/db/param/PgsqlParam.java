/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.param;

import com.github.fabriciofx.fake.db.Param;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.postgresql.PGProperty;

/**
 * Parameter of a PostgreSQL connection URL.
 *
 * <p>The name must be known by the PostgreSQL driver, and the value must be
 * one of the choices when the driver restricts them.</p>
 *
 * @since 0.0.3
 */
public final class PgsqlParam implements Param {

    /**
     * Name.
     */
    private final String name;

    /**
     * Value.
     */
    private final String value;

    /**
     * Ctor.
     *
     * @param name Name
     * @param value Value
     */
    public PgsqlParam(final String name, final String value) {
        this.name = name;
        this.value = value;
    }

    @Override
    public String name() throws Exception {
        if (PGProperty.forName(this.name) == null) {
            throw new IllegalArgumentException(
                String.format("Unknown PostgreSQL parameter '%s'", this.name)
            );
        }
        return this.name;
    }

    @Override
    public String value() throws Exception {
        final String[] choices = PGProperty.forName(this.name()).getChoices();
        if (
            choices != null
                && Arrays.stream(choices).noneMatch(
                    this.value::equalsIgnoreCase
                )
        ) {
            throw new IllegalArgumentException(
                String.format(
                    "Invalid value '%s' for PostgreSQL parameter '%s', expected one of %s",
                    this.value,
                    this.name,
                    Arrays.toString(choices)
                )
            );
        }
        return this.value;
    }

    @Override
    public String asString() throws Exception {
        return String.join(
            "=",
            this.name(),
            URLEncoder.encode(this.value(), StandardCharsets.UTF_8)
        );
    }
}
