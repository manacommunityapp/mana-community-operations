package com.manacommunity.operations;

import com.manacommunity.common.util.SecurityErrorWriter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = {
        "com.manacommunity.operations",
        "com.manacommunity.api",
        "com.manacommunity.common.security"
})
@EntityScan(basePackages = {
        "com.manacommunity.operations",
        "com.manacommunity.api",
        "com.manacommunity.common.model",
        "com.manacommunity.common.user.model"
})
@EnableJpaRepositories(basePackages = {
        "com.manacommunity.operations",
        "com.manacommunity.api",
        "com.manacommunity.common.repository",
        "com.manacommunity.common.user.repository"
})
public class OperationsApplication {

    public static void main(String[] args) {
        SpringApplication.run(OperationsApplication.class, args);
    }

    @Bean
    public SecurityErrorWriter securityErrorWriter() {
        return new SecurityErrorWriter();
    }
}
