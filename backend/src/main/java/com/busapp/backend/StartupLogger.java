package com.busapp.backend;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class StartupLogger implements ApplicationRunner {

    private final Environment env;

    public StartupLogger(Environment env) {
        this.env = env;
    }

    @Value("${spring.datasource.url:<<not-set>>}")
    private String url;

    @Value("${spring.datasource.username:<<not-set>>}")
    private String user;

    @Override
    public void run(ApplicationArguments args) {
        System.out.println("\n==================== StartupLogger ====================");
        System.out.println("spring.datasource.url        = " + url);
        System.out.println("spring.datasource.username   = " + user);
        System.out.println("ENV SPRING_DATASOURCE_USERNAME = " + System.getenv("SPRING_DATASOURCE_USERNAME"));
        System.out.println("ENV DATABASE_URL               = " + System.getenv("DATABASE_URL"));
        System.out.println("JAVA PROP spring.datasource.username = " + System.getProperty("spring.datasource.username"));
        System.out.println("Active profiles: " + String.join(",", env.getActiveProfiles()));
        System.out.println("=======================================================\n");
    }
}
