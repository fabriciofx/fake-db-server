/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.script;

import com.github.fabriciofx.fake.db.Script;
import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.source.H2Source;
import com.github.fabriciofx.fake.db.text.Distinct;
import com.github.fabriciofx.fake.db.text.Drifting;
import com.github.fabriciofx.fake.db.text.Rows;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.cactoos.io.InputOf;
import org.cactoos.text.Joined;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.HasValue;
import org.llorllale.cactoos.matchers.IsText;

/**
 * Tests for {@link SqlScript}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class SqlScriptTest {

    @Test
    void executesEveryStatement() throws Exception {
        final Source source = new H2Source("qmzrt");
        new SqlScript(
            new Joined(
                System.lineSeparator(),
                "CREATE TABLE pet (id INT, name VARCHAR(20));",
                "INSERT INTO pet VALUES (9, 'Xuxa');",
                "INSERT INTO pet VALUES (3, 'Bidu');"
            )
        ).apply(source);
        new Assertion<>(
            "SqlScript cannot execute every statement of the script",
            new Rows(source, "SELECT id, name FROM pet ORDER BY id"),
            new IsText("3:Bidu|9:Xuxa")
        ).affirm();
    }

    @Test
    void joinsStatementSpanningManyLines() throws Exception {
        final Source source = new H2Source("lwkhy");
        new SqlScript(
            new Joined(
                System.lineSeparator(),
                "CREATE TABLE car (",
                "  plate VARCHAR(8),",
                "  made INT",
                ");",
                "INSERT INTO car",
                "  VALUES ('KZP4J17', 1987);"
            )
        ).apply(source);
        new Assertion<>(
            "SqlScript cannot join a statement spanning many lines",
            new Rows(source, "SELECT plate, made FROM car"),
            new IsText("KZP4J17:1987")
        ).affirm();
    }

    @Test
    void ignoresDoubleDashComments() throws Exception {
        final Source source = new H2Source("vgedu");
        new SqlScript(
            new Joined(
                System.lineSeparator(),
                "-- the tree table;",
                "CREATE TABLE tree (kind VARCHAR(10));",
                "  -- DROP TABLE tree;",
                "INSERT INTO tree VALUES ('ipe');"
            )
        ).apply(source);
        new Assertion<>(
            "SqlScript dont ignore lines commented with double dash",
            new Rows(source, "SELECT kind FROM tree"),
            new IsText("ipe")
        ).affirm();
    }

    @Test
    void ignoresDoubleSlashComments() throws Exception {
        final Source source = new H2Source("nfoxa");
        new SqlScript(
            new Joined(
                System.lineSeparator(),
                "// the river table;",
                "CREATE TABLE river (name VARCHAR(15));",
                "\t// DROP TABLE river;",
                "INSERT INTO river VALUES ('Capibaribe');"
            )
        ).apply(source);
        new Assertion<>(
            "SqlScript dont ignore lines commented with double slash",
            new Rows(source, "SELECT name FROM river"),
            new IsText("Capibaribe")
        ).affirm();
    }

    @Test
    void ignoresBlankLines() throws Exception {
        final Source source = new H2Source("tjcpo");
        new SqlScript(
            new Joined(
                System.lineSeparator(),
                "",
                "CREATE TABLE fruit (name VARCHAR(10));",
                "   ",
                "\t",
                "INSERT INTO fruit VALUES ('caju');",
                ""
            )
        ).apply(source);
        new Assertion<>(
            "SqlScript cannot apply a script with blank lines",
            new Rows(source, "SELECT name FROM fruit"),
            new IsText("caju")
        ).affirm();
    }

    @Test
    void readsScriptFromFile(@TempDir final Path dir) throws Exception {
        final Path file = dir.resolve("init-ox4.sql");
        Files.writeString(
            file,
            new Joined(
                System.lineSeparator(),
                "CREATE TABLE city (name VARCHAR(20));",
                "INSERT INTO city VALUES ('Olinda');"
            ).asString(),
            StandardCharsets.UTF_8
        );
        final Source source = new H2Source("ybsiw");
        new SqlScript(new InputOf(file)).apply(source);
        new Assertion<>(
            "SqlScript cannot read the script from a file",
            new Rows(source, "SELECT name FROM city"),
            new IsText("Olinda")
        ).affirm();
    }

    @Test
    void rendersSqlAsGiven() {
        new Assertion<>(
            "SqlScript cannot render the SQL as given",
            new SqlScript(
                new TextOf("  CREATE TABLE juçara (peso INT);  -- açaí")
            ),
            new IsText("  CREATE TABLE juçara (peso INT);  -- açaí")
        ).affirm();
    }

    @Test
    void appliesAfterRenderingInputReadableOnce() throws Exception {
        final Source source = new H2Source("wxupe");
        final Script<Source> script = new SqlScript(
            new InputOf(
                new ByteArrayInputStream(
                    String.join(
                        " ",
                        "CREATE TABLE pitanga (nome VARCHAR(9));",
                        "INSERT INTO pitanga VALUES ('maçã')"
                    ).getBytes(StandardCharsets.UTF_8)
                )
            )
        );
        script.asString();
        script.apply(source);
        new Assertion<>(
            "SqlScript cannot apply a read-once input after rendering it",
            new Rows(source, "SELECT nome FROM pitanga"),
            new IsText("maçã")
        ).affirm();
    }

    @Test
    void givesSameCodeToConcurrentReaders() {
        new Assertion<>(
            "SqlScript gave different code to concurrent readers",
            new Distinct(new SqlScript(new Drifting(40L)), 7),
            new HasValue<>(1)
        ).affirm();
    }
}
