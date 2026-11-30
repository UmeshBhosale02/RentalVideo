package com.rentvideo.service.impl;

import com.rentvideo.dto.request.RegisterRequest;
import com.rentvideo.dto.response.UserResponse;
import com.rentvideo.enums.UserRole;
import com.rentvideo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserServiceImplTest {
  private final UserRepository userRepository = mock(UserRepository.class);
  private final UserServiceImpl userService = new UserServiceImpl(userRepository, new BCryptPasswordEncoder());

  @Test
  void defaultsRegistrationToCustomerAndHashesPassword() {
    when(userRepository.existsByEmail("person@example.com")).thenReturn(false);
    when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    RegisterRequest request = new RegisterRequest(
        " Person@example.com ", "password123", "First", "Last", null);

    UserResponse response = userService.registerUser(request, false);

    assertEquals(UserRole.CUSTOMER, response.role());
    verify(userRepository).save(org.mockito.ArgumentMatchers.argThat(user ->
        user.getEmail().equals("person@example.com")
            && !user.getPassword().equals("password123")
            && new BCryptPasswordEncoder().matches("password123", user.getPassword())));
  }

  @Test
  void publicRegistrationCannotGrantAdminRole() {
    when(userRepository.existsByEmail("person@example.com")).thenReturn(false);
    RegisterRequest request = new RegisterRequest(
        "person@example.com", "password123", "First", "Last", UserRole.ADMIN);

    assertThrows(AccessDeniedException.class, () -> userService.registerUser(request, false));

    verify(userRepository, never()).save(any());
  }
}
