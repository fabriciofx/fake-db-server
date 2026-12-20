/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.param.H2Param;
import java.nio.file.Path;
import org.cactoos.iterable.Mapped;
import org.cactoos.list.ListOf;
import org.cactoos.text.TextOf;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests for {@link H2Url}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.3
 */
final class H2UrlTest {

    @Test
    void buildsFileUrlFromPath(@TempDir final Path dir) throws Exception {
        Assertions.assertEquals(
            String.format("jdbc:h2:file:%s", dir.resolve("açude")),
            new H2Url(dir.resolve("açude")).asString(),
            "H2Url cannot build a file URL from a path"
        );
    }

    @Test
    void buildsAbsoluteUrlFromRelativePath() throws Exception {
        Assertions.assertEquals(
            String.format(
                "jdbc:h2:file:%s;MODE=Derby",
                Path.of("várzea").toAbsolutePath()
            ),
            new H2Url(
                Path.of("várzea"),
                new H2Param("MODE", "Derby")
            ).asString(),
            "H2Url cannot build an absolute URL from a relative path"
        );
    }

    @Test
    void keepsGivenUrl() throws Exception {
        Assertions.assertEquals(
            "jdbc:h2:mem:brejo;MODE=MySQL",
            new H2Url(new TextOf("jdbc:h2:mem:brejo;MODE=MySQL")).asString(),
            "H2Url changed the given URL"
        );
    }

    @Test
    void appendsParams() throws Exception {
        Assertions.assertEquals(
            "jdbc:h2:mem:igarape;MODE=Oracle;LOCK_TIMEOUT=613",
            new H2Url(
                new TextOf("jdbc:h2:mem:igarape"),
                new H2Param("MODE", "Oracle"),
                new H2Param("LOCK_TIMEOUT", "613")
            ).asString(),
            "H2Url cannot append the given parameters"
        );
    }

    @Test
    void appendsIterableOfParams() throws Exception {
        Assertions.assertEquals(
            "jdbc:h2:mem:duna;MODE=DB2;LOCK_TIMEOUT=829",
            new H2Url(
                new TextOf("jdbc:h2:mem:duna"),
                new ListOf<>(
                    new H2Param("MODE", "DB2"),
                    new H2Param("LOCK_TIMEOUT", "829")
                )
            ).asString(),
            "H2Url cannot append an iterable of parameters"
        );
    }

    @Test
    void listsGivenParams() {
        Assertions.assertIterableEquals(
            new ListOf<>(
                "MODE=Derby",
                "LOCK_TIMEOUT=947"
            ),
            new Mapped<>(
                Param::asString,
                new H2Url(
                    Path.of("chapada"),
                    new H2Param("MODE", "Derby"),
                    new H2Param("LOCK_TIMEOUT", "947")
                ).params()
            ),
            "H2Url cannot list the given parameters"
        );
    }

    @Test
    void omitsParamsOfBaseUrl() {
        Assertions.assertIterableEquals(
            new ListOf<>(
                "LOCK_TIMEOUT=389"
            ),
            new Mapped<>(
                Param::asString,
                new H2Url(
                    new TextOf("jdbc:h2:mem:falesia;MODE=MySQL"),
                    new H2Param("LOCK_TIMEOUT", "389")
                ).params()
            ),
            "H2Url listed a parameter written in the base URL"
        );
    }
}
