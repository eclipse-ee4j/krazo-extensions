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
package org.eclipse.krazo.ext.thymeleaf;

import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.mvc.MvcContext;
import org.eclipse.krazo.engine.ViewEngineConfig;
import org.eclipse.krazo.util.PropertyUtils;
import org.thymeleaf.messageresolver.IMessageResolver;

/**
 * Producer for the default MessageResolver used by ThymeleafViewEngine.
 * <p>
 * Message resolvers are additive: {@link DefaultTemplateEngineProducer} registers every
 * {@code @ViewEngineConfig IMessageResolver} it finds, and Thymeleaf consults them by their order.
 * Applications add resolvers by producing their own; they do not replace this one.
 * <p>
 * Unlike the default engine producers, this producer is deliberately <em>not</em> a
 * {@link jakarta.enterprise.inject.Reserve}: when iterating an {@code Instance}, CDI drops reserve
 * beans as soon as a non-reserve bean is present, so the default resolver would disappear from the
 * chain as soon as an application added a custom one.
 *
 * @author Satoshi Seto
 */
public class DefaultMessageResolverProducer {

    @Inject
    private MvcContext mvcContext;

    /**
     * Produces the default DefaultMessageResolver.
     * The basename can be customized via the MVC configuration property
     * {@link ThymeleafProperties#MESSAGES_BASENAME}. Defaults to {@link DefaultMessageResolver#DEFAULT_BASENAME}.
     *
     * @return a {@link DefaultMessageResolver} configured with the appropriate basename
     */
    @Produces
    @ViewEngineConfig
    public IMessageResolver createMessageResolver() {
        final String basename = PropertyUtils.getProperty(mvcContext.getConfig(), 
            ThymeleafProperties.MESSAGES_BASENAME, DefaultMessageResolver.DEFAULT_BASENAME);
        return new DefaultMessageResolver(basename);
    }
}
