/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.krazo.test.ext.handlebars.custom;

import com.github.jknack.handlebars.Handlebars;
import com.github.jknack.handlebars.Helper;
import jakarta.enterprise.inject.Produces;
import org.eclipse.krazo.engine.ViewEngineConfig;

import java.util.Locale;

/**
 * An application-defined engine configuration. It uses neither {@code @Alternative} nor
 * {@code @Specializes}: it takes precedence over the default producer from krazo-handlebars
 * because that producer is a CDI reserve.
 */
public class CustomHandlebarsProducer {

    public static final String HELPER_NAME = "shout";

    @Produces
    @ViewEngineConfig
    public Handlebars customHandlebars() {
        Handlebars handlebars = new Handlebars();
        handlebars.registerHelper(HELPER_NAME,
            (Helper<Object>) (context, options) -> String.valueOf(context).toUpperCase(Locale.ROOT));
        return handlebars;
    }

}
