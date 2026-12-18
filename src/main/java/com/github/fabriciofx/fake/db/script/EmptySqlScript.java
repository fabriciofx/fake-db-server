/*
 * SPDX-FileCopyrightText: Copyright (C) 2025 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.script;

import com.github.fabriciofx.fake.db.Script;
import javax.sql.DataSource;

/**
 * An empty SQL Script.
 *
 * @since 0.0.1
 */
@SuppressWarnings("PMD.UnnecessaryConstructor")
public final class EmptySqlScript implements Script<DataSource> {
    /**
     * Ctor.
     */
    public EmptySqlScript() {
        // Intended empty.
    }

    @Override
    public void run(final DataSource source) throws Exception {
        // Intended empty.
    }
}
