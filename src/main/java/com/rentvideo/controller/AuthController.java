package com.rentvideo.controller;

import com.rentvideo.dto.request.RegisterRequest;
import com.rentvideo.dto.response.ApiResponse;
import com.rentvideo.dto.response.LoginResponse;
import com.rentvideo.dto.response.UserResponse;
import com.rentvideo.security.JwtService;
import com.rentvideo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@RestController
@RequestMapping("/auth")
public class AuthController {
  private final UserService userService;
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;

  public AuthController(UserService userService, AuthenticationManager authenticationManager, JwtService jwtService) {
    this.userService = userService;
    this.authenticationManager = authenticationManager;
    this.jwtService = jwtService;
  }

  @PostMapping("/register")
  public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request,
      Authentication authentication) {
    boolean adminRequest = authentication != null && authentication.getAuthorities().stream()
        .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    UserResponse user = userService.registerUser(request, adminRequest);
    return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("User registered", user));
  }

  @PostMapping("/login")
  public ApiResponse<LoginResponse> login(@RequestHeader(value = "Authorization", required = false) String header) {
    String[] credentials = parseBasicCredentials(header);
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(credentials[0], credentials[1]));
    String token = jwtService.createToken((UserDetails) authentication.getPrincipal());
    return ApiResponse.ok("Login successful", new LoginResponse(token, "Bearer"));
  }

  private String[] parseBasicCredentials(String header) {
    if (header == null || !header.startsWith("Basic ")) {
      throw new BadCredentialsException("Provide email and password using Basic authentication");
    }
    try {
      String decoded = new String(Base64.getDecoder().decode(header.substring(6)), StandardCharsets.UTF_8);
      int separator = decoded.indexOf(':');
      if (separator <= 0) {
        throw new BadCredentialsException("Invalid Basic authentication credentials");
      }
      return new String[] {decoded.substring(0, separator), decoded.substring(separator + 1)};
    } catch (IllegalArgumentException exception) {
      throw new BadCredentialsException("Invalid Basic authentication credentials", exception);
    }
  }
}
