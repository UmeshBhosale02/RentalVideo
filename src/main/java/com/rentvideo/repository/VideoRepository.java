package com.rentvideo.repository;

import com.rentvideo.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VideoRepository extends JpaRepository<Video, Long> {
  Page<Video> findByAvailableTrue(Pageable pageable);

  Optional<Video> findByIdAndAvailableTrue(Long id);
}
