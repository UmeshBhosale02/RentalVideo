package com.rentvideo.service;

import com.rentvideo.dto.request.RegisterRequest;
import com.rentvideo.dto.response.UserResponse;
import com.rentvideo.entity.User;

public interface UserService {
  UserResponse registerUser(RegisterRequest request, boolean adminRequest);

  User findUserByEmail(String email);
}
