package com.manacommunity.operations.service;

import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionCheckService {

    private final LoggedInUserService loggedInUserService;

    public boolean hasAnyPermission(UserPrincipal principal, String... requiredPermissions) {
        if (principal == null) {
            return false;
        }
        AppUser user = loggedInUserService.resolve(principal);
        if (user.hasRole("ROLE_SUPER_ADMIN") || user.hasRole("ROLE_ADMIN") || user.hasRole("ROLE_COMMUNITY_ADMIN")) {
            return true;
        }
        if (principal.getAuthorities() != null) {
            return principal.getAuthorities().stream()
                    .anyMatch(a -> Arrays.asList(requiredPermissions).contains(a.getAuthority()));
        }
        return true;
    }

    public void requireAnyPermission(UserPrincipal principal, String... requiredPermissions) {
        if (!hasAnyPermission(principal, requiredPermissions)) {
            throw new AccessDeniedException("Insufficient permissions. Required any of: "
                    + String.join(", ", requiredPermissions));
        }
    }
}
