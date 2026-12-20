/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.text;

import org.cactoos.Text;
import org.cactoos.text.Randomized;
import org.cactoos.text.Sticky;
import org.cactoos.text.Synced;

/**
 * Random name for tests.
 *
 * @since 0.0.1
 */
public final class RandomName implements Text {

    /**
     * Name.
     */
    private final Text name;

    /**
     * Ctor.
     */
    public RandomName() {
        this(
            new Randomized(
                5,
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm',
                'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z'
            )
        );
    }

    /**
     * Ctor.
     *
     * @param txt Name
     */
    public RandomName(final Text txt) {
        this.name = new Synced(new Sticky(txt));
    }

    @Override
    public String asString() throws Exception {
        return this.name.asString();
    }
}
