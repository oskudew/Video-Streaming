package com.video.streaming.exception;

public class VideoAlreadyExistsException extends RuntimeException {
	
	public VideoAlreadyExistsException(String msg) {
        super(msg);
    }
}
