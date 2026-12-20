/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db;

import org.cactoos.Text;

/**
 * Url.
 *
 * <p>Represents the address of a database.</p>
 *
 * @since 0.0.1
 */
public interface Url extends Text {

    /**
     * Parameters of the URL.
     *
     * <p>Those already written in the text of the base URL are not
     * included.</p>
     *
     * @return The parameters
     */
    Iterable<Param<?>> params();
}
