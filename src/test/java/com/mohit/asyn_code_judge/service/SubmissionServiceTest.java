package com.mohit.asyn_code_judge.service;

import com.mohit.asyn_code_judge.dto.CreateSubmissionRequest;
import com.mohit.asyn_code_judge.entity.Problem;
import com.mohit.asyn_code_judge.entity.Submission;
import com.mohit.asyn_code_judge.entity.User;
import com.mohit.asyn_code_judge.repository.ProblemRepository;
import com.mohit.asyn_code_judge.repository.SubmissionRepository;
import com.mohit.asyn_code_judge.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

    @Mock SubmissionRepository submissions;
    @Mock UserRepository users;
    @Mock ProblemRepository problems;

    @Test
    void storesLanguageInLowercase() {
        SubmissionService service =
                new SubmissionService(submissions, users, problems, new LanguagePolicy(List.of("java")));
        when(users.findById(1L)).thenReturn(Optional.of(mock(User.class)));
        when(problems.findById(2L)).thenReturn(Optional.of(mock(Problem.class)));
        when(submissions.save(any(Submission.class))).thenAnswer(call -> call.getArgument(0));

        var response = service.createSubmission(new CreateSubmissionRequest("Java", 1L, 2L));

        assertEquals("java", response.language());
    }
}
