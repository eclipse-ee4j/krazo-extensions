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
package org.eclipse.krazo.test.ext;

import com.gargoylesoftware.htmlunit.WebClient;
import com.gargoylesoftware.htmlunit.html.HtmlPage;
import org.eclipse.krazo.test.ext.util.WebArchiveBuilder;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.junit.Arquillian;
import org.jboss.arquillian.test.api.ArquillianResource;
import org.jboss.shrinkwrap.api.Archive;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.net.URL;
import java.nio.file.Paths;

import static org.junit.Assert.assertEquals;

/**
 * Verifies that an application can replace a default {@code @ViewEngineConfig} producer by declaring
 * a plain producer of its own, without {@code @Alternative} or {@code @Specializes}. This works because
 * the default producers are CDI 5 reserves.
 */
@RunWith(Arquillian.class)
public class HandlebarsCustomConfigIT {

    private static final String WEB_INF_SRC = "src/main/resources/handlebars-custom/";

    @ArquillianResource
    private URL baseURL;

    private WebClient webClient;

    @Before
    public void setUp() {
        webClient = new WebClient();
        webClient.getOptions().setThrowExceptionOnFailingStatusCode(false);
        webClient.getOptions().setRedirectEnabled(true);
    }

    @Deployment(testable = false, name = "handlebars-custom")
    public static Archive createDeployment() {
        return new WebArchiveBuilder()
            .addPackage("org.eclipse.krazo.test.ext.handlebars.custom")
            .addView(Paths.get(WEB_INF_SRC).resolve("views/greeting.hbs").toFile(), "greeting.hbs")
            .addBeansXml()
            .addDependency("org.eclipse.krazo.ext:krazo-handlebars")
            .build();
    }

    @Test
    public void applicationProducerReplacesDefault() throws Exception {
        final HtmlPage page = webClient.getPage(baseURL + "resources/greeting");
        assertEquals(200, page.getWebResponse().getStatusCode());
        // The "shout" helper is only registered by the application's producer
        assertEquals("HELLO KRAZO", page.getElementById("greeting").getTextContent().trim());
    }
}
