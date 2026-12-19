/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db;

import javax.sql.DataSource;

/**
 * Source.
 *
 * <p>Represents a data source that knows the URL of its database.</p>
 *
 * @since 0.0.3
 */
public interface Source extends DataSource {

    /**
     * URL of the database.
     *
     * @return The URL
     */
    Url url();
}
