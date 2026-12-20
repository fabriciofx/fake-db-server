/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.text;

import org.cactoos.Text;
import org.cactoos.text.Randomized;

/**
 * Text that gives a new random value on each read, after a pause.
 *
 * <p>The pause widens the window in which concurrent readers of an
 * unsynchronized cache compute the value more than once. Used as fixture to
 * verify that a value is read only once, even by concurrent readers.</p>
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 */
public final class Drifting implements Text {

    /**
     * Random value.
     */
    private final Text origin;

    /**
     * Pause before each read, in milliseconds.
     */
    private final long pause;

    /**
     * Ctor.
     *
     * @param pause Pause before each read, in milliseconds
     */
    public Drifting(final long pause) {
        this(
            new Randomized(
                24,
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm',
                'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z'
            ),
            pause
        );
    }

    /**
     * Ctor.
     *
     * @param origin Random value
     * @param pause Pause before each read, in milliseconds
     */
    public Drifting(final Text origin, final long pause) {
        this.origin = origin;
        this.pause = pause;
    }

    @Override
    public String asString() throws Exception {
        Thread.sleep(this.pause);
        return this.origin.asString();
    }
}
