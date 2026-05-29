package com.yourcompany.erp.bootstrap;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(2)
@Slf4j
public class DefaultRolesSeeder implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) {
        log.info("Default roles seeder ready (wire identity persistence when enabled)");
    }
}
