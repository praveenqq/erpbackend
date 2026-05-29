package com.yourcompany.erp.bootstrap;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
@Slf4j
public class DefaultModulesSeeder implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) {
        log.info("Default ERP modules registry seeder ready");
    }
}
