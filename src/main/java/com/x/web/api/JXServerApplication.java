package com.x.web.api;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
//import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableScheduling
//@EnableAspectJAutoProxy
@Slf4j
@EnableTransactionManagement
@EnableFeignClients
@EnableRabbit
//@EnableDiscoveryClient  // nacos register and configuration center
public class JXServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(JXServerApplication.class, args);
    }

}
