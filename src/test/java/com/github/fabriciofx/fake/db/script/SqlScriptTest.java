/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.script;

import com.github.fabriciofx.fake.db.Script;
import com.github.fabriciofx.fake.db.Source;
import com.github.fabriciofx.fake.db.source.H2Source;
import com.github.fabriciofx.fake.db.text.Rows;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.cactoos.io.InputOf;
import org.cactoos.text.Joined;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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
        Assertions.assertEquals(
            "3:Bidu|9:Xuxa",
            new Rows(source, "SELECT id, name FROM pet ORDER BY id").asString(),
            "SqlScript cannot execute every statement of the script"
        );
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
        Assertions.assertEquals(
            "KZP4J17:1987",
            new Rows(source, "SELECT plate, made FROM car").asString(),
            "SqlScript cannot join a statement spanning many lines"
        );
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
        Assertions.assertEquals(
            "ipe",
            new Rows(source, "SELECT kind FROM tree").asString(),
            "SqlScript dont ignore lines commented with double dash"
        );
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
        Assertions.assertEquals(
            "Capibaribe",
            new Rows(source, "SELECT name FROM river").asString(),
            "SqlScript dont ignore lines commented with double slash"
        );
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
        Assertions.assertEquals(
            "caju",
            new Rows(source, "SELECT name FROM fruit").asString(),
            "SqlScript cannot apply a script with blank lines"
        );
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
        Assertions.assertEquals(
            "Olinda",
            new Rows(source, "SELECT name FROM city").asString(),
            "SqlScript cannot read the script from a file"
        );
    }

    @Test
    void rendersSqlAsGiven() throws Exception {
        Assertions.assertEquals(
            "  CREATE TABLE juçara (peso INT);  -- açaí",
            new SqlScript(
                new TextOf("  CREATE TABLE juçara (peso INT);  -- açaí")
            ).asString(),
            "SqlScript cannot render the SQL as given"
        );
    }

    @Test
    void appliesAfterRenderingInputReadableOnce() throws Exception {
        final Source source = new H2Source("wxupe");
        final Script<Source> script = new SqlScript(
            new InputOf(
                new ByteArrayInputStream(
                    "CREATE TABLE pitanga (nome VARCHAR(9)); INSERT INTO pitanga VALUES ('maçã')"
                        .getBytes(StandardCharsets.UTF_8)
                )
            )
        );
        script.asString();
        script.apply(source);
        Assertions.assertEquals(
            "maçã",
            new Rows(source, "SELECT nome FROM pitanga").asString(),
            "SqlScript cannot be applied after rendering an input readable only once"
        );
    }
}
