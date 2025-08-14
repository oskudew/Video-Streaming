package com.video.streaming.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.video.streaming.dto.VideoStreamingDTO;
import com.video.streaming.entity.Video;
import com.video.streaming.entity.VideoStatus;

public interface VideoStreamingRepo extends JpaRepository<Video, Long> {

	Optional<Video> findByTitleAndYearOfRelease(String title, int yearOfRelease);
	
	List<Video> findByStatus(VideoStatus status);
	
	List<Video> findByDirectorContainingIgnoreCaseAndStatus(String director,VideoStatus vs);
	
	List<Video>findByTitleContainingIgnoreCaseAndStatus(String title, VideoStatus vs);
}
