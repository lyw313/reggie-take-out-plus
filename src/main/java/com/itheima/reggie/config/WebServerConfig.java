package com.itheima.reggie.config;

import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Configuration;

/**
 * Web server customization: ensure correct MIME types for font files so browsers receive proper Content-Type
 * for .otf/.ttf/.woff/.woff2 files. This uses a Tomcat factory customizer; if deploying to another container,
 * adjust accordingly.
 */
@Configuration
public class WebServerConfig implements WebServerFactoryCustomizer<TomcatServletWebServerFactory> {

    @Override
    public void customize(TomcatServletWebServerFactory factory) {
        factory.addContextCustomizers(context -> {
            // context is org.apache.catalina.Context
            try {
                context.addMimeMapping("otf", "font/otf");
                context.addMimeMapping("ttf", "font/ttf");
                context.addMimeMapping("woff", "font/woff");
                context.addMimeMapping("woff2", "font/woff2");
            } catch (Exception ignored) {
                // ignore if mapping already exists or unsupported
            }
        });
    }
}

