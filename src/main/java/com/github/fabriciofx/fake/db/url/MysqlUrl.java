/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.Url;
import java.util.regex.Pattern;
import org.cactoos.Text;
import org.cactoos.iterable.IterableOf;
import org.cactoos.scalar.Ternary;

/**
 * MySQL JDBC URL with default SSL and time zone parameters.
 *
 * <p>The defaults are left out when the URL already has any of them.</p>
 *
 * @since 0.0.3
 */
public final class MysqlUrl implements Url {

    /**
     * Origin URL.
     */
    private final Text origin;

    /**
     * Ctor.
     *
     * @param origin Origin URL
     * @param params Parameters
     */
    public MysqlUrl(final Text origin, final Param... params) {
        this(origin, new IterableOf<>(params));
    }

    /**
     * Ctor.
     *
     * @param origin Origin URL
     * @param params Parameters
     */
    public MysqlUrl(final Text origin, final Iterable<Param> params) {
        this.origin = new UrlWithParams(origin, "?", "&", params);
    }

    @Override
    public String asString() throws Exception {
        final String address = this.origin.asString();
        final StringBuilder url = new StringBuilder(address);
        if (
            !Pattern
                .compile("[?&](useSSL|serverTimezone)=")
                .matcher(address)
                .find()
        ) {
            url.append(
                new Ternary<>(address.contains("?"), "&", "?").value()
            ).append("useSSL=false&serverTimezone=UTC");
        }
        return url.toString();
    }
}
