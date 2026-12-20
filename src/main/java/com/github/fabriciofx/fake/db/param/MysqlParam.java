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
 * @since 0.0.3
 */
public final class MysqlParam implements Param {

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
    public MysqlParam(final String name, final String value) {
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
    public String value() throws Exception {
        PropertyDefinitions
            .getPropertyDefinition(PropertyKey.fromValue(this.name()))
            .parseObject(this.value, null);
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
