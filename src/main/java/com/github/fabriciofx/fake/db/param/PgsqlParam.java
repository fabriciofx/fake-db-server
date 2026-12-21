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
 * @param <T> The type of the value
 * @since 0.0.1
 */
public final class PgsqlParam<T> implements Param<T> {

    /**
     * Name.
     */
    private final String name;

    /**
     * Value.
     */
    private final T value;

    /**
     * Ctor.
     *
     * @param name Name
     * @param value Value
     */
    public PgsqlParam(final String name, final T value) {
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
    public T value() throws Exception {
        final String[] choices = PGProperty.forName(this.name()).getChoices();
        if (
            choices != null
                && Arrays.stream(choices).noneMatch(
                    String.valueOf(this.value)::equalsIgnoreCase
                )
        ) {
            throw new IllegalArgumentException(
                String.format(
                    "PostgreSQL parameter '%s' cannot be '%s', choose from %s",
                    this.name,
                    this.value,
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
            URLEncoder.encode(
                String.valueOf(this.value()),
                StandardCharsets.UTF_8
            )
        );
    }
}
