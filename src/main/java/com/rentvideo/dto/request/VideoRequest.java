package com.rentvideo.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VideoRequest(
    @NotBlank @Size(max = 200) String title,
    @NotBlank @Size(max = 200) String director,
    @NotBlank @Size(max = 100) String genre,
    Boolean available) {
}
