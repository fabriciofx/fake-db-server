/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server;

import com.github.fabriciofx.fake.db.Server;

/**
 * Server that provides a fixed text and stops by running a given action.
 *
 * <p>Used as fixture to observe or to break the stop of a server.</p>
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class StubServer implements Server<String> {

    /**
     * Resource.
     */
    private final String text;

    /**
     * Action to run on stop.
     */
    private final Runnable action;

    /**
     * Ctor.
     *
     * @param text Resource
     * @param action Action to run on stop
     */
    StubServer(final String text, final Runnable action) {
        this.text = text;
        this.action = action;
    }

    @Override
    public void start() {
        throw new UnsupportedOperationException("Stub server cannot start");
    }

    @Override
    public void stop() {
        this.action.run();
    }

    @Override
    public String resource() {
        return this.text;
    }

    @Override
    public boolean alive() {
        throw new UnsupportedOperationException("Stub server cannot be alive");
    }

    @Override
    public void close() {
        this.stop();
    }
}
