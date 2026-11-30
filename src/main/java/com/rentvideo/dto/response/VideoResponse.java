package com.rentvideo.dto.response;

public record VideoResponse(Long id, String title, String director, String genre, boolean available) {
}
