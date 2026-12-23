package com.mohit.asyn_code_judge.dto;

import com.mohit.asyn_code_judge.entity.Submission;
import com.mohit.asyn_code_judge.entity.SubmissionStatus;

public record SubmissionResponse(
        Long id,
        String language,
        SubmissionStatus status,
        Long userId,
        Long problemId) {

    public static SubmissionResponse from(Submission s) {
        return new SubmissionResponse(
                s.getId(),
                s.getLanguage(),
                s.getStatus(),
                s.getUser().getId(),
                s.getProblem().getId());
    }
}