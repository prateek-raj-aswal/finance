package com.apos.finance.auth.service;

import com.apos.finance.auth.entity.User;
import com.apos.finance.auth.entity.Workspace;
import com.apos.finance.auth.entity.WorkspaceMember;
import com.apos.finance.auth.repository.UserRepository;
import com.apos.finance.auth.repository.WorkspaceMemberRepository;
import com.apos.finance.auth.repository.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@Transactional
@RequiredArgsConstructor
public class UserProvisioningService {

    private final UserRepository userRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;

    public User findOrCreateUser(String provider, String providerId,
                                  String email, String displayName, String avatarUrl) {
        return userRepository.findByProviderAndProviderId(provider, providerId)
                .map(this::updateLastLogin)
                .orElseGet(() -> userRepository.findByEmail(email)
                        .map(this::updateLastLogin)
                        .orElseGet(() -> createUserWithWorkspace(provider, providerId, email, displayName, avatarUrl)));
    }

    private User updateLastLogin(User user) {
        user.setLastLoginAt(OffsetDateTime.now());
        return userRepository.save(user);
    }

    private User createUserWithWorkspace(String provider, String providerId,
                                          String email, String displayName, String avatarUrl) {
        Workspace workspace = workspaceRepository.save(
                Workspace.builder()
                        .name(displayName != null ? displayName + "'s Workspace" : email + "'s Workspace")
                        .build()
        );

        User user = userRepository.save(
                User.builder()
                        .provider(provider)
                        .providerId(providerId)
                        .email(email)
                        .displayName(displayName)
                        .avatarUrl(avatarUrl)
                        .workspaceId(workspace.getId())
                        .lastLoginAt(OffsetDateTime.now())
                        .build()
        );

        workspaceMemberRepository.save(
                WorkspaceMember.builder()
                        .workspaceId(workspace.getId())
                        .userId(user.getId())
                        .role("OWNER")
                        .build()
        );

        return user;
    }
}
