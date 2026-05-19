package com.apos.finance.config;

import com.apos.finance.auth.repository.AuditLogRepository;
import com.apos.finance.auth.repository.UserRepository;
import com.apos.finance.auth.repository.WorkspaceMemberRepository;
import com.apos.finance.auth.repository.WorkspaceRepository;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Provides Mockito stub beans for the "test" profile where JPA
 * auto-configuration is excluded. Without these stubs the Spring context
 * cannot wire SecurityConfig -> OAuth2LoginSuccessHandler -> services -> repositories.
 */
@Configuration
@Profile("test")
public class TestBeanConfig {

    @Bean
    public UserRepository userRepository() {
        return Mockito.mock(UserRepository.class);
    }

    @Bean
    public WorkspaceRepository workspaceRepository() {
        return Mockito.mock(WorkspaceRepository.class);
    }

    @Bean
    public WorkspaceMemberRepository workspaceMemberRepository() {
        return Mockito.mock(WorkspaceMemberRepository.class);
    }

    @Bean
    public AuditLogRepository auditLogRepository() {
        return Mockito.mock(AuditLogRepository.class);
    }
}
