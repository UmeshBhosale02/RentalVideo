package com.rentvideo.service.impl;

import com.rentvideo.entity.User;
import com.rentvideo.entity.Video;
import com.rentvideo.exception.ConflictException;
import com.rentvideo.repository.RentalRepository;
import com.rentvideo.repository.UserRepository;
import com.rentvideo.repository.VideoRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RentalServiceImplTest {
  private final UserRepository userRepository = mock(UserRepository.class);
  private final VideoRepository videoRepository = mock(VideoRepository.class);
  private final RentalRepository rentalRepository = mock(RentalRepository.class);
  private final RentalServiceImpl rentalService =
      new RentalServiceImpl(userRepository, videoRepository, rentalRepository);

  @Test
  void rejectsRentalWhenCustomerAlreadyHasTwoActiveRentals() {
    User customer = new User();
    customer.setId(8L);
    Video video = new Video();
    video.setId(12L);
    when(userRepository.findByEmailForUpdate("customer@example.com")).thenReturn(Optional.of(customer));
    when(videoRepository.findByIdForUpdate(12L)).thenReturn(Optional.of(video));
    when(rentalRepository.countByUserIdAndReturnedAtIsNull(8L)).thenReturn(2L);

    assertThrows(ConflictException.class, () -> rentalService.rentVideo("customer@example.com", 12L));

    verify(videoRepository).findByIdForUpdate(12L);
    verify(rentalRepository, never()).save(any());
  }

  @Test
  void marksVideoUnavailableWhenRentalIsCreated() {
    User customer = new User();
    customer.setId(8L);
    Video video = new Video();
    video.setId(12L);
    video.setTitle("Example");
    when(userRepository.findByEmailForUpdate("customer@example.com")).thenReturn(Optional.of(customer));
    when(rentalRepository.countByUserIdAndReturnedAtIsNull(8L)).thenReturn(1L);
    when(videoRepository.findByIdForUpdate(12L)).thenReturn(Optional.of(video));
    when(rentalRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    rentalService.rentVideo("customer@example.com", 12L);

    assertFalse(video.isAvailable());
    verify(rentalRepository).save(any());
  }
}
