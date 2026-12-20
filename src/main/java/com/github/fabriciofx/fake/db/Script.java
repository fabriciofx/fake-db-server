/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db;

import javax.sql.DataSource;
import org.cactoos.Text;

/**
 * Script.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @param <T> The resource type to which the script is applied
 * @since 0.0.1
 */
public interface Script<T extends DataSource> extends Text {

    /**
     * Apply this Script to the resource.
     *
     * @param resource The resource
     * @throws Exception if fails
     */
    void apply(T resource) throws Exception;
}
