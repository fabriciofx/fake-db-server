/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Url;
import java.util.regex.Pattern;
import org.cactoos.Text;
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
     */
    public MysqlUrl(final Text origin) {
        this.origin = origin;
    }

    @Override
    public String asString() throws Exception {
        final String address = this.origin.asString();
        final StringBuilder url = new StringBuilder(address);
        if (
            !Pattern
                .compile("[?&](useSSL|useTimezone|serverTimezone)=")
                .matcher(address)
                .find()
        ) {
            url.append(
                new Ternary<>(address.contains("?"), "&", "?").value()
            ).append("useSSL=false&useTimezone=true&serverTimezone=UTC");
        }
        return url.toString();
    }
}
