/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.script;

import com.github.fabriciofx.fake.db.Script;
import java.io.InputStreamReader;
import java.io.LineNumberReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.util.StringJoiner;
import javax.sql.DataSource;
import org.cactoos.Input;
import org.cactoos.Text;
import org.cactoos.io.InputOf;
import org.cactoos.text.Split;

/**
 * Read and execute a SQL Script.
 *
 * @since 0.0.1
 */
public final class SqlScript implements Script<DataSource> {

    /**
     * Input.
     */
    private final Input input;

    /**
     * Ctor.
     *
     * @param sql The SQL code
     */
    public SqlScript(final Text sql) {
        this(new InputOf(sql));
    }

    /**
     * Ctor.
     *
     * @param npt The SQL Script input
     */
    public SqlScript(final Input npt) {
        this.input = npt;
    }

    @Override
    public void run(final DataSource source) throws Exception {
        final StringJoiner joiner = new StringJoiner(" ");
        try (
            Reader reader = new InputStreamReader(
                this.input.stream(),
                StandardCharsets.UTF_8
            )
        ) {
            try (LineNumberReader liner = new LineNumberReader(reader)) {
                while (true) {
                    final String line = liner.readLine();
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
