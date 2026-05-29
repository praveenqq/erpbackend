package com.yourcompany.erp.common.config;

import com.yourcompany.erp.security.currentuser.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;
import java.util.UUID;

@Configuration
@RequiredArgsConstructor
public class AuditorConfig {

    private final CurrentUserProvider currentUserProvider;

    @Bean
    public AuditorAware<UUID> auditorAware() {
        return () -> currentUserProvider.getCurrentUser().map(u -> u.userId());
    }
}
