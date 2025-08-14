package com.video.streaming.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.video.streaming.dto.VideoStreamingDTO;
import com.video.streaming.entity.Video;
import com.video.streaming.entity.VideoStatus;
import com.video.streaming.exception.VideoAlreadyExistsException;
import com.video.streaming.exception.VideoNotFoundException;
import com.video.streaming.repo.VideoStreamingRepo;
import com.video.streaming.util.AppVideoConstants;

@Service
public class VideoStreamingServiceImpl implements VideoStreamingService {
	
	@Autowired
	private VideoStreamingRepo videoStreamingRepo;

	@Override
	public Video publishVideo(Video video) {
		videoStreamingRepo.findByTitleAndYearOfRelease(video.getTitle(), video.getYearOfRelease())
		.ifPresent(existingVideo -> {
			throw new VideoAlreadyExistsException(
					String.format(AppVideoConstants.VIDEO_ALREADY_EXIST, video.getTitle(),video.getYearOfRelease())
					);
		});
		//video.setCreatedAt(LocalDateTime.now());
		return videoStreamingRepo.save(video);
	}
	
	@Override
	public Video updateVideo(Long id, Video updatedVideo) {
		// TODO Auto-generated method stub
		return videoStreamingRepo.findById(id).map( video -> {
			video.setTitle(updatedVideo.getTitle());
			video.setSynopsis(updatedVideo.getSynopsis());
			video.setDirector(updatedVideo.getDirector());
			video.setCast(updatedVideo.getCast());
			video.setYearOfRelease(updatedVideo.getYearOfRelease());
			video.setGenre(updatedVideo.getGenre());
			video.setRunningTime(updatedVideo.getRunningTime());
			video.setVideoUrl(updatedVideo.getVideoUrl());
			return videoStreamingRepo.save(video);
		}).orElseThrow(() -> new VideoNotFoundException(String.format(AppVideoConstants.VIDEO_NOT_FOUND,id)));
	}

	@Override
	public Video partialUpdateVideo(Long id, Video updatevideoField) {
		// TODO Auto-generated method stub
		return videoStreamingRepo.findById(id).map(video-> {
			 if (updatevideoField.getTitle() != null) {
	                video.setTitle(updatevideoField.getTitle());
	            }
	            if (updatevideoField.getSynopsis() != null) {
	                video.setSynopsis(updatevideoField.getSynopsis());
	            }
	            if (updatevideoField.getDirector() != null) {
	                video.setDirector(updatevideoField.getDirector());
	            }
	            if (updatevideoField.getCast() != null) {
	                video.setCast(updatevideoField.getCast());
	            }
	            if (updatevideoField.getYearOfRelease() != 0) {
	                video.setYearOfRelease(updatevideoField.getYearOfRelease());
	            }
	            if (updatevideoField.getGenre() != null) {
	                video.setGenre(updatevideoField.getGenre());
	            }
	            if (updatevideoField.getRunningTime() != 0) {
	                video.setRunningTime(updatevideoField.getRunningTime());
	            }
	            if (updatevideoField.getVideoUrl() != null) {
	                video.setVideoUrl(updatevideoField.getVideoUrl());
	            }
	           //video.setUpdatedAt(LocalDateTime.now());
	            return videoStreamingRepo.save(video);
	        }).orElseThrow(() -> new VideoNotFoundException(String.format(AppVideoConstants.VIDEO_NOT_FOUND, id)));
	    }

	@Override
	public void delistVideo(Long id) {
		// TODO Auto-generated method stub
		Video updateVideo = videoStreamingRepo.findById(id).
		orElseThrow(() -> new VideoNotFoundException(String.format(AppVideoConstants.VIDEO_NOT_FOUND, id)));
		if (updateVideo.getStatus() == VideoStatus.DELISTED) {
	        throw new IllegalStateException("Video is already delisted.");
	    }
		updateVideo.setStatus(VideoStatus.DELISTED);
		videoStreamingRepo.save(updateVideo);
	}

	@Override
	public Optional<Video> loadVideo(Long id) {
		// TODO Auto-generated method stub
		Optional<Video> video = videoStreamingRepo.findById(id);
				video.ifPresent(v->{
			v.setImpressions(v.getImpressions() +1);
			videoStreamingRepo.save(v);
		});
				return video;
	}

	@Override
	public String playVideo(Long id) {
		// TODO Auto-generated method stub
		Video video = videoStreamingRepo.findById(id).orElseThrow(() -> new
				VideoNotFoundException(String.format(AppVideoConstants.VIDEO_NOT_FOUND, id)));
		video.setViews(video.getViews() +1);
		videoStreamingRepo.save(video);
		return video.getVideoUrl();
	}
	
	@Override
	public List<VideoStreamingDTO> listAvailableVideos() {
		return videoStreamingRepo.findByStatus(VideoStatus.ACTIVE).stream()
	            .map(video -> new VideoStreamingDTO(video.getId(), video.getTitle(), video.getDirector(),
	                    video.getGenre(), video.getRunningTime()))
	            .collect(Collectors.toList());
	}

	@Override
	public List<VideoStreamingDTO> searchVideosByDirector(String director) {
		// TODO Auto-generated method stub
		List<Video> findByDirectorList = videoStreamingRepo.findByDirectorContainingIgnoreCaseAndStatus(director, VideoStatus.ACTIVE);
		if(findByDirectorList.isEmpty()) {
			throw new VideoNotFoundException("No videos found for director : " + director);
		}
		return findByDirectorList.stream().map(v ->
		new VideoStreamingDTO(
				v.getId(),v.getTitle(),v.getDirector(),v.getGenre(),v.getRunningTime())
		)
		.collect(Collectors.toList());
	}

	@Override
	public List<VideoStreamingDTO> searchVideosByTitle(String title) {
		// TODO Auto-generated method stub
		List<Video> findByTitleList = videoStreamingRepo.findByTitleContainingIgnoreCaseAndStatus(title, VideoStatus.ACTIVE);
		if(findByTitleList.isEmpty()) {
			throw new VideoNotFoundException("No videos found for title : " + title);
		}
		return findByTitleList.stream().map(v ->
		new VideoStreamingDTO(
				v.getId(),v.getTitle(),v.getDirector(),v.getGenre(),v.getRunningTime())
		)
		.collect(Collectors.toList());
	}

	@Override
	public int getVideoImpressions(Long id) {
		// TODO Auto-generated method stub
		Video video = videoStreamingRepo.findById(id).orElseThrow(() -> new
				VideoNotFoundException(String.format(AppVideoConstants.VIDEO_NOT_FOUND, id)));
		return video.getImpressions();
	}

	@Override
	public int getVideoViews(Long id) {
		// TODO Auto-generated method stub
		return videoStreamingRepo.findById(id).map(Video::getViews).
				orElseThrow(() -> new
						VideoNotFoundException(String.format(AppVideoConstants.VIDEO_NOT_FOUND, id)));
	}

	
	

}
