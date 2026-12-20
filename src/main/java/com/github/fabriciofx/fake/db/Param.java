/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db;

import org.cactoos.Text;

/**
 * Param.
 *
 * <p>Represents a parameter of a connection URL. As text, it is the name and
 * the value ready to be placed in the URL.</p>
 *
 * @param <T> The type of the value
 * @since 0.0.1
 */
public interface Param<T> extends Text {

    /**
     * Name of the parameter.
     *
     * @return The name
     * @throws Exception if the name is invalid
     */
    String name() throws Exception;

    /**
     * Value of the parameter.
     *
     * @return The value
     * @throws Exception if the value is invalid
     */
    T value() throws Exception;
}
