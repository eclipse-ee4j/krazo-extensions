/*
 * Copyright (c) 2014-2015 Oracle and/or its affiliates. All rights reserved.
 * Copyright (c) 2018, 2022 Eclipse Krazo committers and contributors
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

import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.inject.Reserve;
import jakarta.inject.Inject;
import jakarta.mvc.MvcContext;
import jakarta.mvc.engine.ViewEngine;
import org.eclipse.krazo.engine.ViewEngineConfig;
import org.eclipse.krazo.util.PropertyUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.messageresolver.IMessageResolver;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.servlet.IServletWebApplication;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Producer for the TemplateEngine used by ThymeleafViewEngine.
 *
 * @author Christian Kaltepoth
 * @author Eddú Meléndez
 */
public class DefaultTemplateEngineProducer {

	public static final String FILE_SUFFIX = ".html";

	private static final int VIEW_RESOLVER_ORDER = 1;
	private static final int FRAGMENT_RESOLVER_ORDER = 2;

	private final JakartaServletWebApplicationWrapper applicationWrapper;
	private final MvcContext mvcContext;
	private final Instance<IMessageResolver> messageResolvers;

	@Inject
	public DefaultTemplateEngineProducer(
		JakartaServletWebApplicationWrapper applicationWrapper,
		MvcContext mvcContext,
		@Any @ViewEngineConfig Instance<IMessageResolver> messageResolvers) {
		this.applicationWrapper = applicationWrapper;
		this.mvcContext = mvcContext;
		this.messageResolvers = messageResolvers;
	}

	/**
	 * Produces the default configuration. This producer is a CDI reserve, so an application can
	 * replace it by declaring its own {@code @Produces @ViewEngineConfig} producer of the same type.
	 */
	@Produces
	@ViewEngineConfig
	@Reserve
	@Priority(0)
	public TemplateEngine getTemplateEngine() {

		IServletWebApplication servletApplication = applicationWrapper.get();

		final WebApplicationTemplateResolver viewResolver = configureViewResolver(servletApplication);
		final WebApplicationTemplateResolver fragmentResolver = configureFragmentResolver(servletApplication);

		TemplateEngine engine = new TemplateEngine();
		engine.addTemplateResolver(viewResolver);
		engine.addTemplateResolver(fragmentResolver);

		// Add all CDI-managed message resolvers
		// Thymeleaf's TemplateEngine will automatically sort them by order during initialization
		messageResolvers.forEach(engine::addMessageResolver);

		return engine;

	}

	/**
	 * Krazo adds its {@link ViewEngine#VIEW_FOLDER} automatically at views which are returned by a controller instance.
	 * Therefore a {@link WebApplicationTemplateResolver} needs to be configured which is executed first and allows
	 * following resolvers to be executed.
	 *
	 * @param servletApplication the currently used {@link IServletWebApplication} for Thymeleaf
	 * @return a {@link WebApplicationTemplateResolver} for resolving views returned by controllers which contain already
	 * the {@link ViewEngine#VIEW_FOLDER}
	 */
	private WebApplicationTemplateResolver configureViewResolver(IServletWebApplication servletApplication) {
		final WebApplicationTemplateResolver viewResolver = new WebApplicationTemplateResolver(servletApplication);
		viewResolver.setOrder(VIEW_RESOLVER_ORDER);
		viewResolver.setCheckExistence(true);
		viewResolver.setCacheable(usingCache());
		return viewResolver;
	}

	/**
	 * For using fragments inside the default view directory of Jakarta MVC applications without having the need to prefix and suffix
	 * everything with the views directory or file type, we need to use an additional resolver chained behind the default resolver.
	 *
	 * @param servletApplication the currently used {@link IServletWebApplication} for Thymeleaf
	 * @return a {@link WebApplicationTemplateResolver} providing the additional information necessary to resolve fragments
	 */
	private WebApplicationTemplateResolver configureFragmentResolver(final IServletWebApplication servletApplication) {
		final String mvcViewPath = Optional.ofNullable(mvcContext.getConfig().getProperty(ViewEngine.VIEW_FOLDER))
			.map(String::valueOf)
			.orElse(ViewEngine.DEFAULT_VIEW_FOLDER);

		final WebApplicationTemplateResolver fragmentResolver = new WebApplicationTemplateResolver(servletApplication);
		fragmentResolver.setPrefix(mvcViewPath);
		fragmentResolver.setSuffix(FILE_SUFFIX);
		fragmentResolver.setTemplateMode(TemplateMode.HTML);
		fragmentResolver.setCharacterEncoding(StandardCharsets.UTF_8.name());
		fragmentResolver.setOrder(FRAGMENT_RESOLVER_ORDER);
		fragmentResolver.setCacheable(usingCache());

		return fragmentResolver;
	}

	/**
	 * Checks application configuration to see if template caching should be used.
	 * Defaults to {@code true} if not explicitly configured.
	 *
	 * @return {@code true} if caching should be enabled, {@code false} otherwise
	 */
	boolean usingCache() {
		return PropertyUtils.getProperty(mvcContext.getConfig(), ThymeleafProperties.CACHE, true);
	}

}
