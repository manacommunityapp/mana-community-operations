package com.manacommunity.operations.security;

import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.common.user.security.UserPrincipal;
import org.springframework.security.core.GrantedAuthority;

/**
 * Centralizes authentication and tenant-scope verification for community-operations controllers/services.
 */
public final class OpsTenantSupport {

    private OpsTenantSupport() {
    }

    public static UserPrincipal requirePrincipal(UserPrincipal principal) {
        if (principal == null || principal.getUserId() == null) {
            throw new UnauthorizedActionException("Authentication required");
        }
        return principal;
    }

    public static boolean isSuperAdmin(UserPrincipal principal) {
        return hasAnyRole(principal, "SUPER_ADMIN");
    }

    public static boolean hasAnyRole(UserPrincipal principal, String... roles) {
        if (principal == null || principal.getAuthorities() == null) {
            return false;
        }
        for (GrantedAuthority authority : principal.getAuthorities()) {
            String actual = authority.getAuthority();
            if (actual == null) {
                continue;
            }
            String normalizedActual = actual.startsWith("ROLE_") ? actual.substring(5) : actual;
            for (String role : roles) {
                String normalizedExpected = role.startsWith("ROLE_") ? role.substring(5) : role;
                if (normalizedActual.equalsIgnoreCase(normalizedExpected)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static Long resolveCommunityId(UserPrincipal principal, Long requestedCommunityId) {
        UserPrincipal caller = requirePrincipal(principal);
        if (isSuperAdmin(caller)) {
            if (requestedCommunityId != null) {
                return requestedCommunityId;
            }
            if (caller.getCommunityId() != null) {
                return caller.getCommunityId();
            }
            throw new UnauthorizedActionException("Community scope is required");
        }

        Long callerCommunityId = caller.getCommunityId();
        if (callerCommunityId == null) {
            throw new UnauthorizedActionException("Authenticated user is not bound to a community");
        }
        if (requestedCommunityId != null && !requestedCommunityId.equals(callerCommunityId)) {
            throw new UnauthorizedActionException("Cross-community access denied");
        }
        return callerCommunityId;
    }
}
