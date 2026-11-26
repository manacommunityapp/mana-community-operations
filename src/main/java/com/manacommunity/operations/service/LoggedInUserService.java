package com.manacommunity.operations.service;

import com.manacommunity.common.exception.ResourceNotFoundException;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.repository.AppUserRepository;
import com.manacommunity.common.user.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoggedInUserService {

    private final AppUserRepository appUserRepository;

    public AppUser resolve(UserPrincipal principal) {
        if (principal == null || principal.getId() == null) {
            throw new ResourceNotFoundException("Authenticated user principal is missing");
        }
        if (principal.getUser() != null) {
            return principal.getUser();
        }
        return appUserRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", principal.getId()));
    }
}
