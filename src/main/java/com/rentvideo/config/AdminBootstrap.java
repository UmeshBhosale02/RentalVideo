package com.rentvideo.config;

import com.rentvideo.entity.User;
import com.rentvideo.enums.UserRole;
import com.rentvideo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class AdminBootstrap implements ApplicationRunner {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final String email;
  private final String password;

  public AdminBootstrap(UserRepository userRepository, PasswordEncoder passwordEncoder,
      @Value("${app.admin.email:}") String email, @Value("${app.admin.password:}") String password) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.email = email.trim().toLowerCase(Locale.ROOT);
    this.password = password;
  }

  @Override
  public void run(ApplicationArguments args) {
    if (email.isBlank() && password.isBlank()) {
      return;
    }
    if (email.isBlank() || password.isBlank()) {
      throw new IllegalStateException("Configure both ADMIN_EMAIL and ADMIN_PASSWORD to bootstrap an admin");
    }
    if (!userRepository.existsByEmail(email)) {
      User admin = new User();
      admin.setEmail(email);
      admin.setPassword(passwordEncoder.encode(password));
      admin.setFirstName("System");
      admin.setLastName("Administrator");
      admin.setRole(UserRole.ADMIN);
      userRepository.save(admin);
    }
  }
}
