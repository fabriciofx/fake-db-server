/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.param;

import com.github.fabriciofx.fake.db.Param;
import java.util.Arrays;
import java.util.Optional;
import org.sqlite.SQLiteConfig;

/**
 * Parameter of an SQLite connection URL.
 *
 * <p>The name must be known by the SQLite driver, and the value must be one of
 * the choices when the driver restricts them. As the driver does not decode the
 * value, it cannot have the characters that delimit the parameters of a URL.</p>
 *
 * @since 0.0.2
 */
public final class SqliteParam implements Param {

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
    public SqliteParam(final String name, final String value) {
        this.name = name;
        this.value = value;
    }

    @Override
    public String name() throws Exception {
        this.pragma();
        return this.name;
    }

    @Override
    public String value() throws Exception {
        final String[] choices = this.pragma().choices;
        if (
            choices != null
                && Arrays.stream(choices).noneMatch(
                    this.value::equalsIgnoreCase
                )
        ) {
            throw new IllegalArgumentException(
                String.format(
                    "Invalid value '%s' for SQLite parameter '%s', expected one of %s",
                    this.value,
                    this.name,
                    Arrays.toString(choices)
                )
            );
        }
        if (this.value.matches(".*[&=].*")) {
            throw new IllegalArgumentException(
                String.format(
                    "Value of SQLite parameter '%s' cannot have '&' or '='",
                    this.name
                )
            );
        }
        return this.value;
    }

    @Override
    public String asString() throws Exception {
        return String.join("=", this.name(), this.value());
    }

    private SQLiteConfig.Pragma pragma() {
        final Optional<SQLiteConfig.Pragma> found = Arrays
            .stream(SQLiteConfig.Pragma.values())
            .filter(pragma -> pragma.pragmaName.equalsIgnoreCase(this.name))
            .findFirst();
        if (found.isEmpty()) {
            throw new IllegalArgumentException(
                String.format("Unknown SQLite parameter '%s'", this.name)
            );
        }
        return found.get();
    }
}
