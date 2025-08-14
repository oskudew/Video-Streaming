package com.video.streaming.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.video.streaming.dto.VideoStreamingDTO;
import com.video.streaming.entity.Genre;
import com.video.streaming.entity.Video;
import com.video.streaming.entity.VideoStatus;
import com.video.streaming.repo.VideoStreamingRepo;

@ExtendWith(MockitoExtension.class)
public class VideoStreamingServiceImplTest {

	@Mock
	private VideoStreamingRepo videoRepository;

	@InjectMocks
	private VideoStreamingServiceImpl videoService;

	private Video video1;
	private Video video2;

	@BeforeEach
	void setUp() {
		video1 = new Video(1L, "Race", "A mind-bending Action", "Salman", "Atif Karan", 2010, Genre.ACTION, 148,
				VideoStatus.ACTIVE, 100, 50, "url1", null, null);

		video2 = new Video(2L, "DDLJ", "A romantic odyssey", "Christopher Nolan", "Karan Johar", 2014, Genre.HORROR,
				169, VideoStatus.ACTIVE, 200, 100, "url2", null, null);
	}

	@Test
	void testListAvailableVideos() {
		when(videoRepository.findByStatus(VideoStatus.ACTIVE)).thenReturn(Arrays.asList(video1, video2));

		List<VideoStreamingDTO> result = videoService.listAvailableVideos();

		assertEquals(2, result.size());
		assertEquals("Race", result.get(0).getTitle());
		assertEquals("DDLJ", result.get(1).getTitle());
	}

	@Test
	void testPublishVideo() {
		when(videoRepository.findByTitleAndYearOfRelease(video1.getTitle(), video1.getYearOfRelease()))
				.thenReturn(Optional.empty());
		when(videoRepository.save(video1)).thenReturn(video1);

		Video savedVideo = videoService.publishVideo(video1);

		assertNotNull(savedVideo);
		assertEquals("Race", savedVideo.getTitle());
	}

	@Test
	void testUpdateVideo() {
		when(videoRepository.findById(1L)).thenReturn(Optional.of(video1));
		when(videoRepository.save(any(Video.class))).thenReturn(video1);

		Video updatedVideo = new Video();
		updatedVideo.setTitle("Race - Updated");

		Video result = videoService.updateVideo(1L, updatedVideo);

		assertNotNull(result);
		assertEquals("Race - Updated", result.getTitle());
	}

	@Test
	void testGetVideo_Success() {
		when(videoRepository.findById(1L)).thenReturn(Optional.of(video1));

		Optional<Video> result = videoService.loadVideo(1L);

		assertTrue(result.isPresent());
		assertEquals("Race", result.get().getTitle());
	}

	@Test
	void testGetVideo_NotFound() {
	    when(videoRepository.findById(99L)).thenReturn(Optional.empty());

	    Optional<Video> result = videoService.loadVideo(99L);

	    assertTrue(result.isEmpty(), "Expected empty Optional when video is not found");
	}

	@Test
	void testDelistVideo() {
		when(videoRepository.findById(1L)).thenReturn(Optional.of(video1));

		videoService.delistVideo(1L);

		assertEquals(VideoStatus.DELISTED, video1.getStatus());
		verify(videoRepository, times(1)).save(video1);
	}

}
