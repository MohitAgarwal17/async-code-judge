package com.mohit.asyn_code_judge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateSubmissionRequest(
        @NotBlank String language,
        @NotNull Long userId,
        @NotNull Long problemId,

        @Pattern(regexp = "^[^\\x00]*$", message = "must not contain the NUL character")
        @NotBlank @Size(max = 65536)
        String sourceCode
) { }