/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.server;

import com.github.fabriciofx.fake.db.Server;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.cactoos.list.ListOf;

/**
 * Represents a set of servers as a single one.
 *
 * <p>Its resource is made of the resources of all the servers, in the same
 * order, and it is alive while all of them are.</p>
 *
 * @param <T> The type of resource provided by servers
 * @since 0.0.1
 */
@SuppressWarnings("PMD.AvoidCatchingGenericException")
public final class Servers<T> implements Server<Iterable<T>> {

    /**
     * All servers.
     */
    private final List<Server<T>> all;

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
    }

    @Override
    public void start() throws Exception {
        for (final Server<T> server : this.all) {
            if (!server.alive()) {
                server.start();
            }
        }
    }

    @Override
    public void stop() throws IOException {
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

    @Override
    public Iterable<T> resource() throws Exception {
        final List<T> resources = new ArrayList<>(this.all.size());
        for (final Server<T> server : this.all) {
            resources.add(server.resource());
        }
        return resources;
    }

    @Override
    public boolean alive() {
        return this.all.stream().allMatch(Server::alive);
    }

    @Override
    public void close() throws IOException {
        this.stop();
    }
}
