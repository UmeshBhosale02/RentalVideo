package com.rentvideo.service;

import com.rentvideo.dto.response.RentalResponse;

import java.util.List;

public interface RentalService {
  RentalResponse rentVideo(String email, Long videoId);

  RentalResponse returnVideo(String email, Long videoId);

  List<RentalResponse> getUserRentals(String email);
}
