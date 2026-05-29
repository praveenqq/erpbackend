package com.yourcompany.erp.bootstrap;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
@Slf4j
public class StartupDataSeeder implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) {
        log.info("ERP SaaS platform startup seeders initialized");
    }
}
