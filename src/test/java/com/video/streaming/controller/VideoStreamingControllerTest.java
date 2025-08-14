package com.video.streaming.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.video.streaming.entity.Genre;
import com.video.streaming.entity.Video;
import com.video.streaming.entity.VideoStatus;
import com.video.streaming.exception.GlobalExceptionHandler;
import com.video.streaming.exception.VideoNotFoundException;
import com.video.streaming.service.VideoStreamingServiceImpl;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
public class VideoStreamingControllerTest {

	private MockMvc mockMvc;

	@Mock
	private VideoStreamingServiceImpl videoService;

	@InjectMocks
	private VideoStreamingController videoController;

	private ObjectMapper objectMapper = new ObjectMapper();
	private Video testVideo;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		mockMvc = MockMvcBuilders.standaloneSetup(videoController)
				.setControllerAdvice(new GlobalExceptionHandler())
				.build();

		testVideo = new Video(1L, "Test Movie", "Synopsis", "Director", "Cast", 2024, Genre.ACTION, 120,
				VideoStatus.ACTIVE, 0, 0, "http://video-streaming-url.com", null, null);
	}

	@Test
	    void testPublishVideo() throws Exception {
	        when(videoService.publishVideo(any(Video.class))).thenReturn(testVideo);

	        mockMvc.perform(post("/streaming/v1/videos/publishVideos")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(testVideo)))
	                .andExpect(status().isCreated())
	                .andExpect(jsonPath("$.title").value("Test Movie"));

	        verify(videoService, times(1)).publishVideo(any(Video.class));
	    }

	@Test
	    void testGetVideo_Success() throws Exception {
	        when(videoService.loadVideo(1L)).thenReturn(Optional.of(testVideo));

	        mockMvc.perform(get("/streaming/v1/videos/loading/1"))
	                .andExpect(status().isOk())
	                .andExpect(jsonPath("$.id").value(1));

	        verify(videoService, times(1)).loadVideo(1L);
	    }

	@Test
	    void testGetVideo_NotFound() throws Exception {
	        when(videoService.loadVideo(99L)).thenReturn(Optional.empty());

	       mockMvc.perform(get("/streaming/v1/videos/loading/99"))
	               .andExpect(status().isNotFound());
	    }

	@Test
	void testDelistVideo_Success() throws Exception {
		 doThrow(new VideoNotFoundException("Video not found"))
	        .when(videoService).delistVideo(1L);

		mockMvc.perform(delete("/streaming/v1/videos/delist/1")).andExpect(status().isNotFound());

		verify(videoService, times(1)).delistVideo(1L);
	}

}
