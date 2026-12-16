/*
 * Copyright (c) 2014-2015 Oracle and/or its affiliates. All rights reserved.
 * Copyright (c) 2018, 2026 Eclipse Krazo committers and contributors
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
package org.eclipse.krazo.ext.handlebars;

import com.github.jknack.handlebars.Handlebars;
import org.eclipse.krazo.engine.ViewEngineConfig;

import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.inject.Reserve;

/**
 * Producer for the Handlebars instance used by HandlebarsViewEngine.
 *
 * @author Christian Kaltepoth
 */
public class DefaultHandlebarsProducer {
    /**
     * Produces the default configuration. This producer is a CDI reserve, so an application can
     * replace it by declaring its own {@code @Produces @ViewEngineConfig} producer of the same type.
     */
    @Produces
    @ViewEngineConfig
    @Reserve
    @Priority(0)
    public Handlebars getHandlebars() {
        return new Handlebars();
    }

}
