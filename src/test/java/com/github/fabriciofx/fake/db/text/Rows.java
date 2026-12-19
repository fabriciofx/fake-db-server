/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.text;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.StringJoiner;
import javax.sql.DataSource;
import org.cactoos.Text;

/**
 * Rows returned by a SQL query, as text.
 *
 * <p>Columns are separated by a colon and rows by a vertical bar.
 * Used as fixture to verify what a script stored in a database.</p>
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 * @checkstyle NestedTryDepthCheck (500 lines)
 */
public final class Rows implements Text {

    /**
     * Data source.
     */
    private final DataSource source;

    /**
     * SQL query.
     */
    private final String query;

    /**
     * Ctor.
     *
     * @param source Data source
     * @param query SQL query
     */
    public Rows(final DataSource source, final String query) {
        this.source = source;
        this.query = query;
    }

    @Override
    public String asString() throws Exception {
        final StringJoiner rows = new StringJoiner("|");
        try (Connection connection = this.source.getConnection()) {
            try (
                PreparedStatement select = connection.prepareStatement(
                    this.query
                )
            ) {
                try (ResultSet rset = select.executeQuery()) {
                    final int columns = rset.getMetaData().getColumnCount();
                    while (rset.next()) {
                        final StringJoiner row = new StringJoiner(":");
                        for (int column = 1; column <= columns; column += 1) {
                            row.add(rset.getString(column));
                        }
                        rows.add(row.toString());
                    }
                }
            }
        }
        return rows.toString();
    }
}
