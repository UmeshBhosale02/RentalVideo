package com.rentvideo.service;

import com.rentvideo.dto.request.VideoRequest;
import com.rentvideo.dto.response.VideoResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VideoService {
  Page<VideoResponse> getAllAvailableVideos(Pageable pageable);

  VideoResponse getVideoById(Long id);

  VideoResponse createVideo(VideoRequest request);

  VideoResponse updateVideo(Long id, VideoRequest request);

  void deleteVideo(Long id);
}
