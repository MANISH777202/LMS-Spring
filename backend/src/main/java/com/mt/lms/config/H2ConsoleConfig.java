package com.mt.lms.config;

import org.h2.server.web.JakartaWebServlet;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class H2ConsoleConfig {

    @Bean
    public ServletRegistrationBean<jakarta.servlet.Servlet> h2ConsoleServletRegistration() {
        ServletRegistrationBean<jakarta.servlet.Servlet> registration = new ServletRegistrationBean<>(
                new JakartaWebServlet(),
                "/h2-console/*"
        );
        registration.addInitParameter("webAllowOthers", "true");
        registration.addInitParameter("trace", "false");
        registration.setName("H2Console");
        registration.setLoadOnStartup(1);
        return registration;
    }
}
