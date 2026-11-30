package com.rentvideo.repository;

import com.rentvideo.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import jakarta.persistence.LockModeType;

public interface VideoRepository extends JpaRepository<Video, Long> {
  Page<Video> findByAvailableTrue(Pageable pageable);

  Optional<Video> findByIdAndAvailableTrue(Long id);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select v from Video v where v.id = :id")
  Optional<Video> findByIdForUpdate(@Param("id") Long id);
}
