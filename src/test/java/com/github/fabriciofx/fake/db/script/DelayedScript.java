/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.script;

import com.github.fabriciofx.fake.db.Script;
import com.github.fabriciofx.fake.db.Source;

/**
 * Script applied after a pause.
 *
 * <p>The pause widens the window in which concurrent starts of an
 * unsynchronized server apply the script more than once. Used as fixture to
 * verify that a server applies its script only once.</p>
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.4
 */
public final class DelayedScript implements Script<Source> {

    /**
     * Script to apply.
     */
    private final Script<Source> origin;

    /**
     * Pause before applying, in milliseconds.
     */
    private final long pause;

    /**
     * Ctor.
     *
     * @param origin Script to apply
     * @param pause Pause before applying, in milliseconds
     */
    public DelayedScript(final Script<Source> origin, final long pause) {
        this.origin = origin;
        this.pause = pause;
    }

    @Override
    public String asString() throws Exception {
        return this.origin.asString();
    }

    @Override
    public void apply(final Source source) throws Exception {
        Thread.sleep(this.pause);
        this.origin.apply(source);
    }
}
