package com.rentvideo.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rentvideo.exception.ApiError;
import com.rentvideo.security.JwtAuthenticationFilter;
import com.rentvideo.security.JwtService;
import com.rentvideo.security.DatabaseUserDetailsService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.time.Instant;

@Configuration
public class SecurityConfig {
  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  DaoAuthenticationProvider authenticationProvider(DatabaseUserDetailsService userDetailsService,
      PasswordEncoder passwordEncoder) {
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
    provider.setUserDetailsService(userDetailsService);
    provider.setPasswordEncoder(passwordEncoder);
    return provider;
  }

  @Bean
  AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
    return configuration.getAuthenticationManager();
  }

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService,
      DatabaseUserDetailsService userDetailsService, ObjectMapper objectMapper) throws Exception {
    JwtAuthenticationFilter jwtFilter = new JwtAuthenticationFilter(jwtService, userDetailsService);
    AuthenticationEntryPoint entryPoint = (request, response, exception) ->
        writeError(objectMapper, request, response, 401, "Unauthorized", "Authentication is required");
    AccessDeniedHandler deniedHandler = (request, response, exception) ->
        writeError(objectMapper, request, response, 403, "Forbidden", "You are not allowed to perform this action");

    return http
        .csrf(csrf -> csrf.disable())
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .exceptionHandling(errors -> errors.authenticationEntryPoint(entryPoint).accessDeniedHandler(deniedHandler))
        .authorizeHttpRequests(authorize -> authorize
            .requestMatchers("/auth/register", "/auth/login").permitAll()
            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
            .requestMatchers(HttpMethod.GET, "/videos", "/videos/**").permitAll()
            .requestMatchers(HttpMethod.POST, "/videos/*/rent", "/videos/*/return", "/books/*/return")
                .hasAnyRole("CUSTOMER", "ADMIN")
            .requestMatchers(HttpMethod.POST, "/videos").hasRole("ADMIN")
            .requestMatchers(HttpMethod.PUT, "/videos/**").hasRole("ADMIN")
            .requestMatchers(HttpMethod.DELETE, "/videos/**").hasRole("ADMIN")
            .anyRequest().authenticated())
        .authenticationProvider(authenticationProvider(userDetailsService, passwordEncoder()))
        .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
        .build();
  }

  private static void writeError(ObjectMapper objectMapper, HttpServletRequest request,
      jakarta.servlet.http.HttpServletResponse response, int status, String error, String message)
      throws IOException {
    response.setStatus(status);
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    objectMapper.writeValue(response.getOutputStream(),
        new ApiError(Instant.now(), status, error, message, request.getRequestURI()));
  }
}
