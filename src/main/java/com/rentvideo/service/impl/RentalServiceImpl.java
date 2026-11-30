package com.rentvideo.service.impl;

import com.rentvideo.dto.response.RentalResponse;
import com.rentvideo.entity.Rental;
import com.rentvideo.entity.User;
import com.rentvideo.entity.Video;
import com.rentvideo.exception.ConflictException;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.repository.RentalRepository;
import com.rentvideo.repository.UserRepository;
import com.rentvideo.repository.VideoRepository;
import com.rentvideo.service.RentalService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class RentalServiceImpl implements RentalService {
  private final UserRepository userRepository;
  private final VideoRepository videoRepository;
  private final RentalRepository rentalRepository;

  public RentalServiceImpl(UserRepository userRepository, VideoRepository videoRepository,
      RentalRepository rentalRepository) {
    this.userRepository = userRepository;
    this.videoRepository = videoRepository;
    this.rentalRepository = rentalRepository;
  }

  @Override
  public RentalResponse rentVideo(String email, Long videoId) {
    User user = lockUser(email);
    Video video = videoRepository.findByIdForUpdate(videoId)
        .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + videoId));
    if (!video.isAvailable()) {
      throw new ConflictException("Video is not available for rent");
    }
    if (rentalRepository.countByUserIdAndReturnedAtIsNull(user.getId()) >= 2) {
      throw new ConflictException("A user may have at most two active rentals");
    }

    Rental rental = new Rental();
    rental.setUser(user);
    rental.setVideo(video);
    video.setAvailable(false);
    return toResponse(rentalRepository.save(rental));
  }

  @Override
  public RentalResponse returnVideo(String email, Long videoId) {
    User user = lockUser(email);
    Video video = videoRepository.findByIdForUpdate(videoId)
        .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + videoId));
    Rental rental = rentalRepository.findByUserIdAndVideoIdAndReturnedAtIsNull(user.getId(), videoId)
        .orElseThrow(() -> new ResourceNotFoundException("Active rental not found for video id: " + videoId));

    rental.setReturnedAt(Instant.now());
    video.setAvailable(true);
    return toResponse(rental);
  }

  @Override
  @Transactional(readOnly = true)
  public List<RentalResponse> getUserRentals(String email) {
    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    return rentalRepository.findByUserIdOrderByRentedAtDesc(user.getId()).stream()
        .map(this::toResponse)
        .toList();
  }

  private User lockUser(String email) {
    return userRepository.findByEmailForUpdate(email)
        .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
  }

  private RentalResponse toResponse(Rental rental) {
    return new RentalResponse(rental.getId(), rental.getVideo().getId(), rental.getVideo().getTitle(),
        rental.getRentedAt(), rental.getReturnedAt());
  }
}
