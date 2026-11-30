package com.rentvideo.dto.response;

import java.time.Instant;

public record RentalResponse(Long id, Long videoId, String title, Instant rentedAt, Instant returnedAt) {
}
