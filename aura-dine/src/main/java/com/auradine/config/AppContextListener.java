package com.auradine.config;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;

/** Boots the Spring container when Tomcat starts and shares it via the ServletContext. */
public class AppContextListener implements ServletContextListener {

    public static final String CONTEXT_KEY = "auraDineContext";

    private AnnotationConfigApplicationContext springContext;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        springContext = new AnnotationConfigApplicationContext(AppConfig.class);
        sce.getServletContext().setAttribute(CONTEXT_KEY, springContext);
        sce.getServletContext().setAttribute("appName", "Aura Dine");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (springContext != null) springContext.close();
    }
}
