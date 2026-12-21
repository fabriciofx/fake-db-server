/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.param.PgsqlParam;
import org.cactoos.iterable.Mapped;
import org.cactoos.list.ListOf;
import org.cactoos.text.Joined;
import org.cactoos.text.Randomized;
import org.cactoos.text.TextOf;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.IsText;

/**
 * Tests for {@link PgsqlUrl}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class PgsqlUrlTest {

    @Test
    void buildsUrlFromHostPortAndDatabase() {
        new Assertion<>(
            "PgsqlUrl cannot build a URL from host, port and database",
            new PgsqlUrl("vm7", 6871, "colheita"),
            new IsText("jdbc:postgresql://vm7:6871/colheita")
        ).affirm();
    }

    @Test
    void keepsGivenUrl() {
        new Assertion<>(
            "PgsqlUrl changed the given URL",
            new PgsqlUrl(
                new Joined(
                    "&",
                    "jdbc:postgresql://vm4:7093/moinho?loginTimeout=13",
                    "ssl=true"
                )
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:postgresql://vm4:7093/moinho?loginTimeout=13",
                    "ssl=true"
                )
            )
        ).affirm();
    }

    @Test
    void appendsParams() {
        new Assertion<>(
            "PgsqlUrl cannot append the given parameters",
            new PgsqlUrl(
                "vm3", 5903, "serra",
                new PgsqlParam<>("sslmode", "disable"),
                new PgsqlParam<>("loginTimeout", 29)
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:postgresql://vm3:5903/serra?sslmode=disable",
                    "loginTimeout=29"
                )
            )
        ).affirm();
    }

    @Test
    void appendsIterableOfParams() {
        new Assertion<>(
            "PgsqlUrl cannot append an iterable of parameters",
            new PgsqlUrl(
                "vm8", 6317, "vale",
                new ListOf<>(
                    new PgsqlParam<>("sslmode", "allow"),
                    new PgsqlParam<>("loginTimeout", 31)
                )
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:postgresql://vm8:6317/vale?sslmode=allow",
                    "loginTimeout=31"
                )
            )
        ).affirm();
    }

    @Test
    void appendsParamAfterExistingOnes() {
        new Assertion<>(
            "PgsqlUrl cannot append a parameter after the existing ones",
            new PgsqlUrl(
                new TextOf("jdbc:postgresql://vm1:5519/foz?ssl=true"),
                new PgsqlParam<>("loginTimeout", 37)
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:postgresql://vm1:5519/foz?ssl=true",
                    "loginTimeout=37"
                )
            )
        ).affirm();
    }

    @Test
    void listsGivenParams() {
        new Assertion<>(
            "PgsqlUrl cannot list the given parameters",
            new ListOf<>(
                new Mapped<>(
                    Param::asString,
                    new PgsqlUrl(
                        "vm2", 6029, "outeiro",
                        new PgsqlParam<>("sslmode", "prefer"),
                        new PgsqlParam<>("loginTimeout", 41)
                    ).params()
                )
            ),
            new IsEqual<>(
                new ListOf<>(
                    "sslmode=prefer",
                    "loginTimeout=41"
                )
            )
        ).affirm();
    }

    @Test
    void buildsUrlFromHostPortAndDatabaseText() {
        new Assertion<>(
            "PgsqlUrl cannot build a URL from host, port and database text",
            new PgsqlUrl("vm9", 7219, new TextOf("planalto")),
            new IsText("jdbc:postgresql://vm9:7219/planalto")
        ).affirm();
    }

    @Test
    void buildsUrlFromHostGivenAsText() {
        new Assertion<>(
            "PgsqlUrl cannot build a URL from a host given as text",
            new PgsqlUrl(
                new TextOf("vm5"),
                6553,
                new TextOf("cascata"),
                new PgsqlParam<>("loginTimeout", 47)
            ),
            new IsText("jdbc:postgresql://vm5:6553/cascata?loginTimeout=47")
        ).affirm();
    }

    @Test
    void keepsSameUrlOnEveryRead() throws Exception {
        final PgsqlUrl url = new PgsqlUrl(
            new Randomized(7, 't', 'a', '9', 'v', 'k'),
            2471,
            new Randomized(8, 'o', 'c', 'x', 'm')
        );
        new Assertion<>(
            "PgsqlUrl changed between two reads",
            url,
            new IsText(url.asString())
        ).affirm();
    }
}
