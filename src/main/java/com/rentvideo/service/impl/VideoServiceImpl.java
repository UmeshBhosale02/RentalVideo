package com.rentvideo.service.impl;

import com.rentvideo.dto.request.VideoRequest;
import com.rentvideo.dto.response.VideoResponse;
import com.rentvideo.entity.Video;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.exception.ConflictException;
import com.rentvideo.repository.RentalRepository;
import com.rentvideo.repository.VideoRepository;
import com.rentvideo.service.VideoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class VideoServiceImpl implements VideoService {
  private final VideoRepository videoRepository;
  private final RentalRepository rentalRepository;

  public VideoServiceImpl(VideoRepository videoRepository, RentalRepository rentalRepository) {
    this.videoRepository = videoRepository;
    this.rentalRepository = rentalRepository;
  }

  @Override
  @Transactional(readOnly = true)
  public Page<VideoResponse> getAllAvailableVideos(Pageable pageable) {
    return videoRepository.findByAvailableTrue(pageable).map(this::toResponse);
  }

  @Override
  @Transactional(readOnly = true)
  public VideoResponse getVideoById(Long id) {
    Video video = videoRepository.findByIdAndAvailableTrue(id)
        .orElseThrow(() -> new ResourceNotFoundException("Available video not found with id: " + id));
    return toResponse(video);
  }

  @Override
  public VideoResponse createVideo(VideoRequest request) {
    Video video = new Video();
    video.setTitle(request.title().trim());
    video.setDirector(request.director().trim());
    video.setGenre(request.genre().trim());
    video.setAvailable(request.available() == null || request.available());
    return toResponse(videoRepository.save(video));
  }

  @Override
  public VideoResponse updateVideo(Long id, VideoRequest request) {
    Video video = videoRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
    video.setTitle(request.title().trim());
    video.setDirector(request.director().trim());
    video.setGenre(request.genre().trim());
    if (request.available() != null) {
      if (request.available() && rentalRepository.existsByVideoIdAndReturnedAtIsNull(id)) {
        throw new ConflictException("A video with an active rental cannot be marked available");
      }
      video.setAvailable(request.available());
    }
    return toResponse(videoRepository.save(video));
  }

  @Override
  public void deleteVideo(Long id) {
    if (!videoRepository.existsById(id)) {
      throw new ResourceNotFoundException("Video not found with id: " + id);
    }
    if (rentalRepository.existsByVideoId(id)) {
      throw new ConflictException("A video with rental history cannot be deleted");
    }
    videoRepository.deleteById(id);
  }

  private VideoResponse toResponse(Video video) {
    return new VideoResponse(video.getId(), video.getTitle(), video.getDirector(), video.getGenre(),
        video.isAvailable());
  }
}
