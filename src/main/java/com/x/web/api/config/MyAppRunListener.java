package com.x.web.api.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ConfigurableBootstrapContext;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringApplicationRunListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;

import java.time.Duration;


@Slf4j
public class MyAppRunListener implements SpringApplicationRunListener {
    private SpringApplication application;
    public MyAppRunListener(SpringApplication app, String[] args){
        this.application = app;
    }

    @Override
    public void starting(ConfigurableBootstrapContext bootstrapContext) {
        //SpringApplicationRunListener.super.starting(bootstrapContext);
        log.info("MySpringApplicationRunListener....starting....");
    }

    @Override
    public void started(ConfigurableApplicationContext context, Duration timeTaken) {
        //SpringApplicationRunListener.super.started(context, timeTaken);
        log.info("MySpringApplicationRunListener....started....");
    }

    @Override
    public void ready(ConfigurableApplicationContext context, Duration timeTaken) {
        //SpringApplicationRunListener.super.ready(context, timeTaken);
        log.info("MySpringApplicationRunListener....running....");
    }

    @Override
    public void environmentPrepared(ConfigurableBootstrapContext bootstrapContext, ConfigurableEnvironment environment) {
        //SpringApplicationRunListener.super.environmentPrepared(bootstrapContext, environment);
        log.info("MySpringApplicationRunListener....environmentPrepared....");
    }

    @Override
    public void failed(ConfigurableApplicationContext context, Throwable exception) {
        log.info("MySpringApplicationRunListener....failed....");
    }

    @Override
    public void contextPrepared(ConfigurableApplicationContext context) {
        log.info("MySpringApplicationRunListener....contextPrepared....");
    }

    @Override
    public void contextLoaded(ConfigurableApplicationContext context) {
        log.info("MySpringApplicationRunListener....contextLoaded....");
    }
}
