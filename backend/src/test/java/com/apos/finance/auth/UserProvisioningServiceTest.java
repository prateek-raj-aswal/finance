package com.apos.finance.auth;

import com.apos.finance.auth.entity.User;
import com.apos.finance.auth.entity.Workspace;
import com.apos.finance.auth.entity.WorkspaceMember;
import com.apos.finance.auth.repository.UserRepository;
import com.apos.finance.auth.repository.WorkspaceMemberRepository;
import com.apos.finance.auth.repository.WorkspaceRepository;
import com.apos.finance.auth.service.UserProvisioningService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserProvisioningServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WorkspaceRepository workspaceRepository;

    @Mock
    private WorkspaceMemberRepository workspaceMemberRepository;

    private UserProvisioningService service;

    @BeforeEach
    void setUp() {
        service = new UserProvisioningService(userRepository, workspaceRepository, workspaceMemberRepository);
    }

    @Test
    void newUser_createsWorkspaceAndUser() {
        when(userRepository.findByProviderAndProviderId("GOOGLE", "google-123")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());

        UUID workspaceId = UUID.randomUUID();
        Workspace savedWorkspace = Workspace.builder().id(workspaceId).name("Test User's Workspace").build();
        when(workspaceRepository.save(any(Workspace.class))).thenReturn(savedWorkspace);

        UUID userId = UUID.randomUUID();
        User savedUser = User.builder()
                .id(userId)
                .provider("GOOGLE")
                .providerId("google-123")
                .email("new@example.com")
                .displayName("Test User")
                .workspaceId(workspaceId)
                .build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        WorkspaceMember savedMember = WorkspaceMember.builder()
                .id(UUID.randomUUID())
                .workspaceId(workspaceId)
                .userId(userId)
                .role("OWNER")
                .build();
        when(workspaceMemberRepository.save(any(WorkspaceMember.class))).thenReturn(savedMember);

        User result = service.findOrCreateUser("GOOGLE", "google-123", "new@example.com", "Test User", null);

        assertThat(result.getId()).isEqualTo(userId);
        assertThat(result.getEmail()).isEqualTo("new@example.com");

        verify(workspaceRepository, times(1)).save(any(Workspace.class));
        verify(userRepository, times(1)).save(any(User.class));

        ArgumentCaptor<WorkspaceMember> memberCaptor = ArgumentCaptor.forClass(WorkspaceMember.class);
        verify(workspaceMemberRepository, times(1)).save(memberCaptor.capture());
        assertThat(memberCaptor.getValue().getRole()).isEqualTo("OWNER");
        assertThat(memberCaptor.getValue().getWorkspaceId()).isEqualTo(workspaceId);
        assertThat(memberCaptor.getValue().getUserId()).isEqualTo(userId);
    }

    @Test
    void existingUser_updatesLastLogin() {
        UUID userId = UUID.randomUUID();
        UUID workspaceId = UUID.randomUUID();
        User existingUser = User.builder()
                .id(userId)
                .provider("GOOGLE")
                .providerId("google-123")
                .email("existing@example.com")
                .workspaceId(workspaceId)
                .lastLoginAt(OffsetDateTime.now().minusDays(1))
                .build();

        when(userRepository.findByProviderAndProviderId("GOOGLE", "google-123"))
                .thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = service.findOrCreateUser("GOOGLE", "google-123", "existing@example.com", "Existing User", null);

        assertThat(result.getId()).isEqualTo(userId);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getLastLoginAt()).isAfter(OffsetDateTime.now().minusMinutes(1));

        verify(workspaceRepository, never()).save(any());
        verify(workspaceMemberRepository, never()).save(any());
    }

    @Test
    void existingUserByEmail_linksToNewProvider() {
        UUID userId = UUID.randomUUID();
        UUID workspaceId = UUID.randomUUID();
        User existingUser = User.builder()
                .id(userId)
                .provider("GITHUB")
                .providerId("github-456")
                .email("shared@example.com")
                .workspaceId(workspaceId)
                .lastLoginAt(OffsetDateTime.now().minusDays(2))
                .build();

        when(userRepository.findByProviderAndProviderId("GOOGLE", "google-789")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("shared@example.com")).thenReturn(Optional.of(existingUser));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = service.findOrCreateUser("GOOGLE", "google-789", "shared@example.com", "Shared User", null);

        assertThat(result.getId()).isEqualTo(userId);

        verify(userRepository, times(1)).save(any(User.class));
        verify(workspaceRepository, never()).save(any());
        verify(workspaceMemberRepository, never()).save(any());
    }
}
