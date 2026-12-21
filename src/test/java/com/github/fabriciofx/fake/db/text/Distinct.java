/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.text;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.cactoos.Scalar;
import org.cactoos.Text;

/**
 * Number of distinct values a text gives to readers that read it at once.
 *
 * <p>All the readers start together, each in its own thread, and each of them
 * waits a limited time for its value, ten seconds unless given. Used as
 * fixture to verify that a text gives the same value to concurrent
 * readers.</p>
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 */
public final class Distinct implements Scalar<Integer> {

    /**
     * Text to read.
     */
    private final Text text;

    /**
     * Number of concurrent readers.
     */
    private final int readers;

    /**
     * Longest wait of each reader, in seconds.
     */
    private final long seconds;

    /**
     * Ctor.
     *
     * @param text Text to read
     * @param readers Number of concurrent readers
     */
    public Distinct(final Text text, final int readers) {
        this(text, readers, 10L);
    }

    /**
     * Ctor.
     *
     * @param text Text to read
     * @param readers Number of concurrent readers
     * @param seconds Longest wait of each reader, in seconds
     */
    public Distinct(final Text text, final int readers, final long seconds) {
        this.text = text;
        this.readers = readers;
        this.seconds = seconds;
    }

    @Override
    public Integer value() throws Exception {
        try (
            ExecutorService pool = Executors.newFixedThreadPool(this.readers)
        ) {
            try {
                final CountDownLatch start = new CountDownLatch(1);
                final List<Future<String>> reads = new ArrayList<>(
                    this.readers
                );
                for (int reader = 0; reader < this.readers; reader += 1) {
                    reads.add(
                        pool.submit(
                            () -> {
                                start.await();
                                return this.text.asString();
                            }
                        )
                    );
                }
                start.countDown();
                final Set<String> values = new HashSet<>(this.readers);
                for (final Future<String> read : reads) {
                    values.add(read.get(this.seconds, TimeUnit.SECONDS));
                }
                return values.size();
            } finally {
                pool.shutdownNow();
            }
        }
    }
}
