package com.manacommunity.api.user.service;

import com.manacommunity.common.exception.ResourceNotFoundException;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.repository.AppUserRepository;
import com.manacommunity.common.user.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service("legacyOpsLoggedInUserService")
@RequiredArgsConstructor
public class LoggedInUserService {

    private final AppUserRepository userRepository;

    public AppUser resolve(UserPrincipal principal) {
        if (principal == null || principal.getId() == null) {
            throw new ResourceNotFoundException("User", "principal", "null");
        }
        if (principal.getUser() != null) {
            return principal.getUser();
        }
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", String.valueOf(principal.getId())));
    }
}
