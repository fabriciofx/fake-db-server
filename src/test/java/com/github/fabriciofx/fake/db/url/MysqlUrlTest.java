/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.param.MysqlParam;
import com.github.fabriciofx.fake.db.text.Distinct;
import com.github.fabriciofx.fake.db.text.Drifting;
import org.cactoos.iterable.Mapped;
import org.cactoos.list.ListOf;
import org.cactoos.text.Joined;
import org.cactoos.text.Randomized;
import org.cactoos.text.TextOf;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.Test;
import org.llorllale.cactoos.matchers.Assertion;
import org.llorllale.cactoos.matchers.HasValue;
import org.llorllale.cactoos.matchers.IsText;

/**
 * Tests for {@link MysqlUrl}.
 *
 * <p>There is no thread-safety guarantee.</p>
 *
 * @since 0.0.1
 */
final class MysqlUrlTest {

    @Test
    void addsDefaultsToUrlWithoutParameters() {
        new Assertion<>(
            "MysqlUrl cannot add the defaults to a URL without parameters",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm3:4091/frota")
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://vm3:4091/frota?useSSL=false",
                    "serverTimezone=UTC"
                )
            )
        ).affirm();
    }

    @Test
    void addsDefaultsAfterUnrelatedParameters() {
        new Assertion<>(
            "MysqlUrl cannot add the defaults after unrelated parameters",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm8:5127/safra?connectTimeout=731")
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://vm8:5127/safra?connectTimeout=731",
                    "useSSL=false",
                    "serverTimezone=UTC"
                )
            )
        ).affirm();
    }

    @Test
    void addsDefaultsWhenDatabaseIsNamedAfterParameter() {
        new Assertion<>(
            "MysqlUrl confused the database name with a parameter",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm5:6203/useSSL")
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://vm5:6203/useSSL?useSSL=false",
                    "serverTimezone=UTC"
                )
            )
        ).affirm();
    }

    @Test
    void keepsUrlWithSslConfigured() {
        new Assertion<>(
            "MysqlUrl changed a URL that configures SSL",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm2:3719/adega?useSSL=true")
            ),
            new IsText("jdbc:mysql://vm2:3719/adega?useSSL=true")
        ).affirm();
    }

    @Test
    void keepsUrlWithServerTimezoneConfigured() {
        new Assertion<>(
            "MysqlUrl changed a URL that configures the server time zone",
            new MysqlUrl(
                new Joined(
                    "&",
                    "jdbc:mysql://vm9:5871/uva?maxRows=12",
                    "serverTimezone=America/Recife"
                )
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://vm9:5871/uva?maxRows=12",
                    "serverTimezone=America/Recife"
                )
            )
        ).affirm();
    }

    @Test
    void appendsParams() {
        new Assertion<>(
            "MysqlUrl cannot append the given parameters",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm4:3907/ilha"),
                new MysqlParam<>("useSSL", true),
                new MysqlParam<>("connectTimeout", 557)
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://vm4:3907/ilha?useSSL=true",
                    "connectTimeout=557"
                )
            )
        ).affirm();
    }

    @Test
    void appendsIterableOfParams() {
        new Assertion<>(
            "MysqlUrl cannot append an iterable of parameters",
            new MysqlUrl(
                new TextOf("jdbc:mysql://vm7:4219/cais"),
                new ListOf<>(
                    new MysqlParam<>("useSSL", true),
                    new MysqlParam<>("connectTimeout", 683)
                )
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://vm7:4219/cais?useSSL=true",
                    "connectTimeout=683"
                )
            )
        ).affirm();
    }

    @Test
    void listsGivenParams() {
        new Assertion<>(
            "MysqlUrl cannot list the given parameters",
            new ListOf<>(
                new Mapped<>(
                    Param::asString,
                    new MysqlUrl(
                        new TextOf("jdbc:mysql://vm6:4519/engenho"),
                        new MysqlParam<>("useSSL", true),
                        new MysqlParam<>("connectTimeout", 557)
                    ).params()
                )
            ),
            new IsEqual<>(
                new ListOf<>(
                    "useSSL=true",
                    "connectTimeout=557"
                )
            )
        ).affirm();
    }

    @Test
    void listsDefaultsAfterGivenParams() {
        new Assertion<>(
            "MysqlUrl cannot list the defaults after the given parameters",
            new ListOf<>(
                new Mapped<>(
                    Param::asString,
                    new MysqlUrl(
                        new TextOf("jdbc:mysql://vm1:5309/sertao"),
                        new MysqlParam<>("connectTimeout", 859)
                    ).params()
                )
            ),
            new IsEqual<>(
                new ListOf<>(
                    "connectTimeout=859",
                    "useSSL=false",
                    "serverTimezone=UTC"
                )
            )
        ).affirm();
    }

    @Test
    void omitsDefaultsConfiguredInBaseUrl() {
        new Assertion<>(
            "MysqlUrl listed the defaults though the base URL configures SSL",
            new ListOf<>(
                new Mapped<>(
                    Param::asString,
                    new MysqlUrl(
                        new TextOf("jdbc:mysql://vm5:4637/garoa?useSSL=true"),
                        new MysqlParam<>("connectTimeout", 271)
                    ).params()
                )
            ),
            new IsEqual<>(new ListOf<>("connectTimeout=271"))
        ).affirm();
    }

    @Test
    void buildsUrlFromHostGivenAsText() {
        new Assertion<>(
            "MysqlUrl cannot build a URL from a host given as text",
            new MysqlUrl(
                new TextOf("vm6"),
                4729,
                new TextOf("varanda"),
                new MysqlParam<>("connectTimeout", 53)
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://vm6:4729/varanda?connectTimeout=53",
                    "useSSL=false",
                    "serverTimezone=UTC"
                )
            )
        ).affirm();
    }

    @Test
    void buildsUrlFromHostPortAndDatabase() {
        new Assertion<>(
            "MysqlUrl cannot build a URL from host, port and database",
            new MysqlUrl(
                "vm7",
                5381,
                "pomar",
                new MysqlParam<>("connectTimeout", 61)
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://vm7:5381/pomar?connectTimeout=61",
                    "useSSL=false",
                    "serverTimezone=UTC"
                )
            )
        ).affirm();
    }

    @Test
    void buildsUrlFromHostPortAndDatabaseText() {
        new Assertion<>(
            "MysqlUrl cannot build a URL from host, port and database text",
            new MysqlUrl(
                "vm8",
                4157,
                new TextOf("quinta"),
                new ListOf<>(new MysqlParam<>("maxRows", 19))
            ),
            new IsText(
                new Joined(
                    "&",
                    "jdbc:mysql://vm8:4157/quinta?maxRows=19",
                    "useSSL=false",
                    "serverTimezone=UTC"
                )
            )
        ).affirm();
    }

    @Test
    void keepsSameUrlOnEveryRead() throws Exception {
        final MysqlUrl url = new MysqlUrl(
            new Randomized(15, 'e', 'i', '3', 'g', 'w')
        );
        new Assertion<>(
            "MysqlUrl changed between two reads",
            url,
            new IsText(url.asString())
        ).affirm();
    }

    @Test
    void givesSameUrlToConcurrentReaders() {
        new Assertion<>(
            "MysqlUrl gave different URLs to concurrent readers",
            new Distinct(new MysqlUrl(new Drifting(40L)), 10),
            new HasValue<>(1)
        ).affirm();
    }
}
