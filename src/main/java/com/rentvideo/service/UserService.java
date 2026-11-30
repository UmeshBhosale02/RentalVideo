package com.rentvideo.service;

import com.rentvideo.dto.request.RegisterRequest;
import com.rentvideo.dto.response.UserResponse;
import com.rentvideo.entity.User;

public interface UserService {
  UserResponse registerUser(RegisterRequest request);

  User findUserByEmail(String email);
}
