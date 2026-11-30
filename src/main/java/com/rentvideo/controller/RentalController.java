package com.rentvideo.controller;

import com.rentvideo.dto.response.ApiResponse;
import com.rentvideo.dto.response.RentalResponse;
import com.rentvideo.service.RentalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class RentalController {
  private final RentalService rentalService;

  public RentalController(RentalService rentalService) {
    this.rentalService = rentalService;
  }

  @PostMapping("/videos/{videoId}/rent")
  public ResponseEntity<ApiResponse<RentalResponse>> rentVideo(@PathVariable Long videoId,
      Authentication authentication) {
    RentalResponse rental = rentalService.rentVideo(authentication.getName(), videoId);
    return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Video rented", rental));
  }

  @PostMapping({"/books/{videoId}/return", "/videos/{videoId}/return"})
  public ApiResponse<RentalResponse> returnVideo(@PathVariable Long videoId, Authentication authentication) {
    return ApiResponse.ok("Video returned", rentalService.returnVideo(authentication.getName(), videoId));
  }

  @GetMapping("/rentals/me")
  public ApiResponse<List<RentalResponse>> getMyRentals(Authentication authentication) {
    return ApiResponse.ok("Your rentals", rentalService.getUserRentals(authentication.getName()));
  }
}
