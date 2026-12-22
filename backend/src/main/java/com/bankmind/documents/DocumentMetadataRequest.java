package com.bankmind.documents;

import java.time.LocalDate;
import java.util.Set;

import com.bankmind.identity.DocumentCategory;
import com.bankmind.identity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record DocumentMetadataRequest(
    @NotBlank String documentName,
    @NotNull DocumentCategory category,
    @NotNull DocumentClassification classification,
    @NotBlank String owner,
    @NotNull LocalDate effectiveDate,
    LocalDate expiryDate,
    @NotEmpty Set<@NotNull Role> allowedRoles,
    @NotBlank String version
) {
}
