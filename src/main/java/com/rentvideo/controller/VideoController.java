package com.rentvideo.controller;

import com.rentvideo.dto.request.VideoRequest;
import com.rentvideo.dto.response.ApiResponse;
import com.rentvideo.dto.response.VideoResponse;
import com.rentvideo.service.VideoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/videos")
public class VideoController {
  private final VideoService videoService;

  public VideoController(VideoService videoService) {
    this.videoService = videoService;
  }

  @GetMapping
  public ApiResponse<Page<VideoResponse>> getAvailableVideos(Pageable pageable) {
    return ApiResponse.ok("Available videos", videoService.getAllAvailableVideos(pageable));
  }

  @GetMapping("/{videoId}")
  public ApiResponse<VideoResponse> getVideo(@PathVariable Long videoId) {
    return ApiResponse.ok("Video details", videoService.getVideoById(videoId));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<VideoResponse>> createVideo(@Valid @RequestBody VideoRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(ApiResponse.ok("Video created", videoService.createVideo(request)));
  }

  @PutMapping("/{videoId}")
  public ApiResponse<VideoResponse> updateVideo(@PathVariable Long videoId,
      @Valid @RequestBody VideoRequest request) {
    return ApiResponse.ok("Video updated", videoService.updateVideo(videoId, request));
  }

  @DeleteMapping("/{videoId}")
  public ApiResponse<Void> deleteVideo(@PathVariable Long videoId) {
    videoService.deleteVideo(videoId);
    return ApiResponse.ok("Video deleted", null);
  }
}
