/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.param;

import com.github.fabriciofx.fake.db.Param;
import java.util.Properties;
import org.h2.engine.ConnectionInfo;

/**
 * Parameter of a H2 connection URL.
 *
 * <p>The name must be a setting known by the H2 driver.</p>
 *
 * @since 0.0.3
 */
public final class H2Param implements Param {

    /**
     * Name.
     */
    private final String label;

    /**
     * Value.
     */
    private final String content;

    /**
     * Ctor.
     *
     * @param name Name
     * @param value Value
     */
    public H2Param(final String name, final String value) {
        this.label = name;
        this.content = value;
    }

    @Override
    public String name() throws Exception {
        new ConnectionInfo(
            String.format("jdbc:h2:mem:;%s=TRUE", this.label),
            new Properties(),
            "",
            "file user"
        );
        return this.label;
    }

    @Override
    public String value() throws Exception {
        return this.content;
    }

    @Override
    public String asString() throws Exception {
        return String.join(
            "=",
            this.name(),
            this.value().replace("\\", "\\\\").replace(";", "\\;")
        );
    }
}
