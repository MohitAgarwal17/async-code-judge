package com.mohit.asyn_code_judge.dto;

import com.mohit.asyn_code_judge.entity.Difficulty;
import com.mohit.asyn_code_judge.entity.Problem;

import java.time.Instant;

public record ProblemResponse(
        Long id,
        String title,
        String slug,
        String description,
        Difficulty difficulty,
        int timeLimitMs,
        int memoryLimitMb,
        Instant createdAt) {

    public static ProblemResponse from(Problem p) {
        return new ProblemResponse(
                p.getId(),
                p.getTitle(),
                p.getSlug(),
                p.getDescription(),
                p.getDifficulty(),
                p.getTimeLimitMs(),
                p.getMemoryLimitMb(),
                p.getCreatedAt());
    }
}