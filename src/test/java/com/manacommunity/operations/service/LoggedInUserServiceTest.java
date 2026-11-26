package com.manacommunity.operations.service;

import com.manacommunity.common.exception.ResourceNotFoundException;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.repository.AppUserRepository;
import com.manacommunity.common.user.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoggedInUserServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private LoggedInUserService loggedInUserService;

    private AppUser sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = new AppUser();
        sampleUser.setId(15L);
        sampleUser.setEmail("ops.manager@example.com");
    }

    @Test
    void resolve_returnsUserFromPrincipal_whenAlreadyPresent() {
        UserPrincipal principal = new UserPrincipal(15L, sampleUser.getEmail(), "secret", Collections.emptyList(), sampleUser);

        AppUser result = loggedInUserService.resolve(principal);

        assertNotNull(result);
        assertEquals(15L, result.getId());
        verifyNoInteractions(appUserRepository);
    }

    @Test
    void resolve_fetchesFromDatabase_whenPrincipalHasNoEmbeddedUser() {
        UserPrincipal principal = new UserPrincipal(25L, "test@example.com", "secret", Collections.emptyList(), null);

        AppUser dbUser = new AppUser();
        dbUser.setId(25L);
        when(appUserRepository.findById(25L)).thenReturn(Optional.of(dbUser));

        AppUser result = loggedInUserService.resolve(principal);

        assertNotNull(result);
        assertEquals(25L, result.getId());
        verify(appUserRepository).findById(25L);
    }

    @Test
    void resolve_throwsException_whenPrincipalIsNull() {
        assertThrows(ResourceNotFoundException.class, () -> loggedInUserService.resolve(null));
    }

    @Test
    void resolve_throwsException_whenUserNotFoundInDb() {
        UserPrincipal principal = new UserPrincipal(99L, "test@example.com", "secret", Collections.emptyList(), null);
        when(appUserRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> loggedInUserService.resolve(principal));
    }
}
