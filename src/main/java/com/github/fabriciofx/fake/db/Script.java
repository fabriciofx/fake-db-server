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
 * @param <T> The resource type when script will run
 * @since 0.0.1
 */
public interface Script<T extends DataSource> extends Text {

    /**
     * Execute this Script on the resource.
     *
     * @param resource The resource
     * @throws Exception if fails
     */
    void run(T resource) throws Exception;
}
