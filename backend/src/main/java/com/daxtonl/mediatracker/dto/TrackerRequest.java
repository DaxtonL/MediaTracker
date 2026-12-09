package com.daxtonl.mediatracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TrackerRequest(@NotBlank @Size(max = 255) String name) {}