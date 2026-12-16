package org.eclipse.krazo.ext.jinja2;

import com.hubspot.jinjava.Jinjava;

import org.eclipse.krazo.engine.ViewEngineConfig;

import jakarta.annotation.Priority;
import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.inject.Reserve;

/**
 * Producer for {@link com.hubspot.jinjava.Jinjava} used by {@link Jinja2ViewEngine}.
 * 
 * @author Jeremias Weber
 */
public class DefaultJinjavaProducer {
    
    /**
     * Produces the default configuration. This producer is a CDI reserve, so an application can
     * replace it by declaring its own {@code @Produces @ViewEngineConfig} producer of the same type.
     */
    @Produces
    @ViewEngineConfig
    @Reserve
    @Priority(0)
    public Jinjava getJinjava() {
        return new Jinjava();
    }

}
