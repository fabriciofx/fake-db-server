/*
 * SPDX-FileCopyrightText: Copyright (C) 2025-2026 Fabrício Barros Cabral
 * SPDX-License-Identifier: MIT
 */
package com.github.fabriciofx.fake.db.url;

import com.github.fabriciofx.fake.db.Param;
import com.github.fabriciofx.fake.db.Url;
import org.cactoos.Text;

/**
 * URL followed by parameters.
 *
 * <p>The opening goes before the first parameter of the URL and the separator
 * goes before each of the others.</p>
 *
 * @since 0.0.3
 */
final class UrlWithParams implements Url {

    /**
     * Origin URL.
     */
    private final Text origin;

    /**
     * Opening of the parameters.
     */
    private final String opening;

    /**
     * Separator of the parameters.
     */
    private final String separator;

    /**
     * Parameters.
     */
    private final Iterable<Param> params;

    /**
     * Ctor.
     *
     * @param origin Origin URL
     * @param opening Opening of the parameters
     * @param separator Separator of the parameters
     * @param params Parameters
     */
    UrlWithParams(
        final Text origin,
        final String opening,
        final String separator,
        final Iterable<Param> params
    ) {
        this.origin = origin;
        this.opening = opening;
        this.separator = separator;
        this.params = params;
    }

    @Override
    public String asString() throws Exception {
        final StringBuilder url = new StringBuilder(this.origin.asString());
        for (final Param param : this.params) {
            if (url.indexOf(this.opening) < 0) {
                url.append(this.opening);
            } else {
                url.append(this.separator);
            }
            url.append(param.asString());
        }
        return url.toString();
    }
}
