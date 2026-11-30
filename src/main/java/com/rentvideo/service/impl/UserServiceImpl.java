package com.rentvideo.service.impl;

import com.rentvideo.dto.request.RegisterRequest;
import com.rentvideo.dto.response.UserResponse;
import com.rentvideo.entity.User;
import com.rentvideo.enums.UserRole;
import com.rentvideo.exception.DuplicateEmailException;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.repository.UserRepository;
import com.rentvideo.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserServiceImpl implements UserService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public UserResponse registerUser(RegisterRequest request) {
    String email = request.email().trim().toLowerCase();
    if (userRepository.existsByEmail(email)) {
      throw new DuplicateEmailException("Email is already registered: " + email);
    }
    User user = new User();
    user.setEmail(email);
    user.setPassword(passwordEncoder.encode(request.password()));
    user.setFirstName(request.firstName().trim());
    user.setLastName(request.lastName().trim());
    user.setRole(UserRole.CUSTOMER);
    User saved = userRepository.save(user);
    return toResponse(saved);
  }

  @Override
  @Transactional(readOnly = true)
  public User findUserByEmail(String email) {
    return userRepository.findByEmail(email)
        .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
  }

  private UserResponse toResponse(User user) {
    return new UserResponse(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(), user.getRole());
  }
}
