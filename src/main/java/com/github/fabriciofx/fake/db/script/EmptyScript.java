/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.script;

import com.github.fabriciofx.fake.db.Script;
import com.github.fabriciofx.fake.db.Source;

/**
 * An empty SQL Script.
 *
 * @since 0.0.1
 */
public final class EmptyScript implements Script<Source> {

    /**
     * Ctor.
     */
    public EmptyScript() {
        // Intended empty.
    }

    @Override
    public String asString() throws Exception {
        return "";
    }

    @Override
    public void apply(final Source source) throws Exception {
        // Intended empty.
    }
}
