package com.video.streaming.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.video.streaming.dto.VideoStreamingDTO;
import com.video.streaming.entity.Video;
import com.video.streaming.exception.VideoNotFoundException;
import com.video.streaming.service.VideoStreamingService;
import com.video.streaming.util.AppVideoConstants;

import jakarta.validation.Valid;


@RestController
@RequestMapping(AppVideoConstants.BASE_URL_U1)
public class VideoStreamingController {

	private static final Logger logger = LoggerFactory.getLogger(VideoStreamingController.class); 
	
	@Autowired
	private VideoStreamingService videoStreamingService;
	
	@PostMapping("/publishVideos")
	public ResponseEntity<Video> publishVideo(@Valid @RequestBody Video video){
		logger.info("Publishing new video: ", video.getTitle());
		Video saveVideo = videoStreamingService.publishVideo(video);
		logger.info("Video Publish successfully ", saveVideo.getId());
		return ResponseEntity.status(HttpStatus.CREATED).body(saveVideo);
	}
	
	@PutMapping("/update/{id}")
	public ResponseEntity<Video> updateVideo(@PathVariable Long id,@Valid @RequestBody Video video) {
		return ResponseEntity.ok(videoStreamingService.updateVideo(id, video));
	}
	
	@PatchMapping("/partialUpdate/{id}")
	public ResponseEntity<Video> partialUpdateVideo(@PathVariable Long id, @RequestBody Video updatedFields) {
		Video updatedVideo = videoStreamingService.partialUpdateVideo(id, updatedFields);
		return ResponseEntity.ok(updatedVideo);
	}
	
	@DeleteMapping("/delist/{id}")
	public ResponseEntity<String> delistVideo(@PathVariable Long id) {
		logger.info(AppVideoConstants.DELIST_VIDEO, id);
		videoStreamingService.delistVideo(id);
		return ResponseEntity.ok(AppVideoConstants.VIDEO_DELIST_SUCCESS);
	}
	
	@GetMapping("/loading/{id}")
	public ResponseEntity<Video> loadVideo(@PathVariable Long id) {
		logger.debug(AppVideoConstants.FETCH_VIDEO_DETAILS, id);
		return ResponseEntity.ok(videoStreamingService.loadVideo(id).orElseThrow(() -> {
			logger.warn(AppVideoConstants.VIDEO_NOT_FOUND, id);
			return new VideoNotFoundException(String.format(AppVideoConstants.VIDEO_NOT_FOUND, id));
		}));
	}
	
	@GetMapping("/{id}/play")
	public ResponseEntity<String> playVideo(@PathVariable Long id) {
		return ResponseEntity.ok(videoStreamingService.playVideo(id));
	}
	
	@GetMapping("/listVideo")
	public ResponseEntity<List<VideoStreamingDTO>> listAvailableVideos() {
		List<VideoStreamingDTO> videos = videoStreamingService.listAvailableVideos() ;
		return ResponseEntity.ok(videos);
	}
	
	@GetMapping("/search")
	public ResponseEntity<List<VideoStreamingDTO>> searchVideos(@RequestParam(required = false) String director,
			@RequestParam(required = false) String title) {
		List<VideoStreamingDTO> videos;
		if (director != null) {
			videos = videoStreamingService.searchVideosByDirector(director);
		} else if (title != null) {
			videos = videoStreamingService.searchVideosByTitle(title);
		} else {
			videos = List.of();
		}
		return ResponseEntity.ok(videos);
	}
	
	@GetMapping("/{id}/engagement")
	public ResponseEntity<String> getEngagementStats(@PathVariable Long id) {
		int impressions = videoStreamingService.getVideoImpressions(id);
		int views = videoStreamingService.getVideoViews(id);
		return ResponseEntity.ok("Impressions: " + impressions + ", Views: " + views);
	}
	
}
