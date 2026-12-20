/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.script;

import com.github.fabriciofx.fake.db.Script;
import com.github.fabriciofx.fake.db.Source;
import java.io.InputStreamReader;
import java.io.LineNumberReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.util.StringJoiner;
import org.cactoos.Input;
import org.cactoos.Text;
import org.cactoos.io.InputOf;
import org.cactoos.text.Split;
import org.cactoos.text.Sticky;
import org.cactoos.text.Synced;
import org.cactoos.text.TextOf;

/**
 * Read and execute a SQL Script.
 *
 * <p>The input is read only once, on the first use of the script, even by
 * concurrent readers.</p>
 *
 * @since 0.0.1
 */
public final class SqlScript implements Script<Source> {

    /**
     * SQL code.
     */
    private final Text code;

    /**
     * Ctor.
     *
     * @param input The SQL Script input
     */
    public SqlScript(final Input input) {
        this(new TextOf(input));
    }

    /**
     * Ctor.
     *
     * @param sql The SQL code
     */
    public SqlScript(final Text sql) {
        this.code = new Synced(new Sticky(sql));
    }

    @Override
    public String asString() throws Exception {
        return this.code.asString();
    }

    @Override
    public void apply(final Source source) throws Exception {
        final StringJoiner joiner = new StringJoiner(" ");
        try (
            Reader reader = new InputStreamReader(
                new InputOf(this.code).stream(),
                StandardCharsets.UTF_8
            )
        ) {
            try (LineNumberReader lnr = new LineNumberReader(reader)) {
                while (true) {
                    final String line = lnr.readLine();
                    if (line == null) {
                        break;
                    }
                    final String trimmed = line.trim();
                    if (!trimmed.isEmpty()
                        && !trimmed.startsWith("--")
                        && !trimmed.startsWith("//")) {
                        joiner.add(trimmed);
                    }
                }
            }
        }
        try (Connection connection = source.getConnection()) {
            try (Statement stmt = connection.createStatement()) {
                for (final Text cmd : new Split(joiner.toString(), ";")) {
                    final String sql = cmd.asString().trim();
                    stmt.execute(sql);
                }
            }
        }
    }
}
