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
import org.cactoos.text.Randomized;
import org.cactoos.text.TextOf;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;

/**
 * Tests for {@link H2Url}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class H2UrlTest {

    @Test
    void buildsFileUrlFromPath(@TempDir final Path dir) {
        new Assertion<>(
            "H2Url cannot build a file URL from a path",
            new H2Url(dir.resolve("açude")),
            new IsText(String.format("jdbc:h2:file:%s", dir.resolve("açude")))
        ).affirm();
    }

    @Test
    void buildsAbsoluteUrlFromRelativePath() {
        new Assertion<>(
            "H2Url cannot build an absolute URL from a relative path",
            new H2Url(
                Path.of("várzea"),
                new H2Param<>("MODE", "Derby")
            ),
            new IsText(
                String.format(
                    "jdbc:h2:file:%s;MODE=Derby",
                    Path.of("várzea").toAbsolutePath()
                )
            )
        ).affirm();
    }

    @Test
    void keepsGivenUrl() {
        new Assertion<>(
            "H2Url changed the given URL",
            new H2Url(new TextOf("jdbc:h2:mem:brejo;MODE=MySQL")),
            new IsText("jdbc:h2:mem:brejo;MODE=MySQL")
        ).affirm();
    }

    @Test
    void appendsParams() {
        new Assertion<>(
            "H2Url cannot append the given parameters",
            new H2Url(
                new TextOf("jdbc:h2:mem:igarape"),
                new H2Param<>("MODE", "Oracle"),
                new H2Param<>("LOCK_TIMEOUT", 613)
            ),
            new IsText("jdbc:h2:mem:igarape;MODE=Oracle;LOCK_TIMEOUT=613")
        ).affirm();
    }

    @Test
    void appendsIterableOfParams() {
        new Assertion<>(
            "H2Url cannot append an iterable of parameters",
            new H2Url(
                new TextOf("jdbc:h2:mem:duna"),
                new ListOf<>(
                    new H2Param<>("MODE", "DB2"),
                    new H2Param<>("LOCK_TIMEOUT", 829)
                )
            ),
            new IsText("jdbc:h2:mem:duna;MODE=DB2;LOCK_TIMEOUT=829")
        ).affirm();
    }

    @Test
    void listsGivenParams() {
        new Assertion<>(
            "H2Url cannot list the given parameters",
            new ListOf<>(
                new Mapped<>(
                    Param::asString,
                    new H2Url(
                        Path.of("chapada"),
                        new H2Param<>("MODE", "Derby"),
                        new H2Param<>("LOCK_TIMEOUT", 947)
                    ).params()
                )
            ),
            new IsEqual<>(
                new ListOf<>(
                    "MODE=Derby",
                    "LOCK_TIMEOUT=947"
                )
            )
        ).affirm();
    }

    @Test
    void omitsParamsOfBaseUrl() {
        new Assertion<>(
            "H2Url listed a parameter written in the base URL",
            new ListOf<>(
                new Mapped<>(
                    Param::asString,
                    new H2Url(
                        new TextOf("jdbc:h2:mem:falesia;MODE=MySQL"),
                        new H2Param<>("LOCK_TIMEOUT", 389)
                    ).params()
                )
            ),
            new IsEqual<>(
                new ListOf<>(
                    "LOCK_TIMEOUT=389"
                )
            )
        ).affirm();
    }

    @Test
    void keepsSameUrlOnEveryRead() throws Exception {
        final H2Url url = new H2Url(
            new Randomized(10, 'r', 'h', '5', 'q', 'y')
        );
        new Assertion<>(
            "H2Url changed between two reads",
            url,
            new IsText(url.asString())
        ).affirm();
    }
}
