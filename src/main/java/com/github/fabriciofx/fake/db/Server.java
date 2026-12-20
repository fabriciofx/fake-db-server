/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db;

import java.io.IOException;

/**
 * Server.
 *
 * <p>Represents a server.</p>
 *
 * @param <T> The resource type provided by the server
 * @since 0.0.1
 */
public interface Server<T> extends AutoCloseable {

    /**
     * Start the server.
     *
     * @throws Exception If fails
     */
    void start() throws Exception;

    /**
     * Stop the server.
     *
     * @throws Exception If fails
     */
    void stop() throws Exception;

    /**
     * Create a resource from server.
     *
     * @return A resource T
     * @throws Exception if fails
     */
    T resource() throws Exception;

    /**
     * Check if the server has started and has not been stopped.
     *
     * @return True if the server is alive
     * @since 0.0.2
     */
    boolean alive();

    @Override
    void close() throws IOException;
}
