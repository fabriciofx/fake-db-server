/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db;

import java.io.Closeable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.cactoos.Scalar;
import org.cactoos.list.ListOf;
import org.cactoos.scalar.Sticky;

/**
 * Represents a set of servers.
 *
 * @param <T> The type of resource provided by servers
 * @since 0.0.1
 */
@SuppressWarnings("PMD.AvoidCatchingGenericException")
public final class Servers<T> implements Closeable {

    /**
     * All servers.
     */
    private final List<Server<T>> all;

    /**
     * Servers already started.
     */
    private final Scalar<List<Server<T>>> started;

    /**
     * Ctor.
     *
     * @param servers Servers
     */
    @SafeVarargs
    public Servers(final Server<T>... servers) {
        this(new ListOf<>(servers));
    }

    /**
     * Ctor.
     *
     * @param servers Servers
     */
    public Servers(final List<Server<T>> servers) {
        this.all = new ListOf<>(servers);
        this.started = new Sticky<>(
            () -> {
                for (final Server<T> server : this.all) {
                    server.start();
                }
                return this.all;
            }
        );
    }

    /**
     * Get a list of valid resources.
     *
     * <p>The servers are started only once, on the first call.</p>
     *
     * @return A list of resources
     * @throws Exception if fails
     */
    public Iterable<T> resources() throws Exception {
        final List<T> resources = new ArrayList<>(this.all.size());
        for (final Server<T> server : this.started.value()) {
            resources.add(server.resource());
        }
        return resources;
    }

    @Override
    public void close() throws IOException {
        final List<Exception> failures = new ArrayList<>(this.all.size());
        for (final Server<T> server : this.all) {
            try {
                server.stop();
                // @checkstyle IllegalCatchCheck (1 line)
            } catch (final Exception ex) {
                failures.add(ex);
            }
        }
        if (!failures.isEmpty()) {
            final IOException failure = new IOException(
                String.format(
                    "Cannot stop %d of %d servers",
                    failures.size(),
                    this.all.size()
                ),
                failures.get(0)
            );
            failures.stream().skip(1L).forEach(failure::addSuppressed);
            throw failure;
        }
    }
}
