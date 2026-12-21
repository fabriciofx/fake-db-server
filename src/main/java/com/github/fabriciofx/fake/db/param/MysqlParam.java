/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.param;

import com.github.fabriciofx.fake.db.Param;
import com.mysql.cj.conf.PropertyDefinitions;
import com.mysql.cj.conf.PropertyKey;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Parameter of a MySQL connection URL.
 *
 * <p>The name and the value must be accepted by the MySQL driver.</p>
 *
 * @param <T> The type of the value
 * @since 0.0.1
 */
public final class MysqlParam<T> implements Param<T> {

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
    public MysqlParam(final String name, final T value) {
        this.name = name;
        this.value = value;
    }

    @Override
    public String name() throws Exception {
        if (PropertyKey.fromValue(this.name) == null) {
            throw new IllegalArgumentException(
                String.format("Unknown MySQL parameter '%s'", this.name)
            );
        }
        return this.name;
    }

    @Override
    public T value() throws Exception {
        PropertyDefinitions
            .getPropertyDefinition(PropertyKey.fromValue(this.name()))
            .parseObject(String.valueOf(this.value), null);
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
