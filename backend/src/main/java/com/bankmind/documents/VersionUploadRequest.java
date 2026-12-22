package com.bankmind.documents;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VersionUploadRequest(
    @NotBlank String version,
    @NotNull LocalDate effectiveDate,
    LocalDate expiryDate
) {
}
