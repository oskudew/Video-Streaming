package com.video.streaming.service;

import java.util.List;
import java.util.Optional;

import com.video.streaming.dto.VideoStreamingDTO;
import com.video.streaming.entity.Video;


public interface VideoStreamingService {

	public Video publishVideo(Video video); 
	public Video updateVideo(Long id, Video video);
	public List<VideoStreamingDTO> listAvailableVideos();
	public Video partialUpdateVideo(Long id, Video video);
	public void delistVideo(Long id);
	public Optional<Video> loadVideo(Long id);
	public String playVideo(Long id);
	public List<VideoStreamingDTO> searchVideosByDirector(String director);
	public List<VideoStreamingDTO> searchVideosByTitle(String title);
	public int getVideoImpressions(Long id);
	public int getVideoViews(Long id);
}
