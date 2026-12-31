package com.mohit.asyn_code_judge.service;

import com.mohit.asyn_code_judge.dto.CreateSubmissionRequest;
import com.mohit.asyn_code_judge.entity.*;
import com.mohit.asyn_code_judge.exception.*;
import com.mohit.asyn_code_judge.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceTest {

    @Mock
    SubmissionRepository submissions;
    @Mock
    UserRepository users;
    @Mock
    ProblemRepository problems;

    private SubmissionService service;

    @BeforeEach
    void setUp() {
        service = new SubmissionService(submissions, users, problems,
                new LanguagePolicy(List.of("java")));
    }

    @Test
    void storesLanguageInLowercase() {
        when(users.findById(1L)).thenReturn(Optional.of(mock(User.class)));
        when(problems.findById(2L)).thenReturn(Optional.of(mock(Problem.class)));
        when(submissions.save(any(Submission.class))).thenAnswer(call -> call.getArgument(0));

        var response = service.createSubmission(new CreateSubmissionRequest("Java", 1L, 2L, "class Main {}"));

        assertEquals("java", response.language());
        verify(submissions).save(argThat(s -> "class Main {}".equals(s.getSourceCode())));
    }

    @Test
    void rejectsUnsupportedLanguage() {
        CreateSubmissionRequest request = new CreateSubmissionRequest("ruby", 1L, 1L, "class Main {}");

        assertThrows(UnsupportedLanguageException.class, () -> service.createSubmission(request));

        verifyNoInteractions(submissions, users, problems);
    }

    @Test
    void rejectsUnknownUser() {
        when(users.findById(2L)).thenReturn(Optional.empty());
        CreateSubmissionRequest request = new CreateSubmissionRequest("java", 2L, 1L, "class Main {}");

        assertThrows(UserNotFoundException.class, () -> service.createSubmission(request));

        verifyNoInteractions(submissions, problems);
    }

    @Test
    void rejectsUnknownProblem() {
        when(users.findById(1L)).thenReturn(Optional.of(mock(User.class)));
        when(problems.findById(2L)).thenReturn(Optional.empty());
        CreateSubmissionRequest request = new CreateSubmissionRequest("java", 1L, 2L, "class Main {}");

        assertThrows(ProblemNotFoundException.class, () -> service.createSubmission(request));

        verifyNoInteractions(submissions);
    }

    @Test
    void savesNewSubmissionAsQueued() {
        when(users.findById(1L)).thenReturn(Optional.of(mock(User.class)));
        when(problems.findById(1L)).thenReturn(Optional.of(mock(Problem.class)));
        when(submissions.save(any(Submission.class))).thenAnswer(call -> call.getArgument(0));

        var response = service.createSubmission(new CreateSubmissionRequest("java", 1L, 1L, "class Main {}"));

        assertEquals(SubmissionStatus.QUEUED, response.status());
    }

    @Test
    void deletingMissingSubmissionDeletesNothing() {
        when(submissions.existsById(1L)).thenReturn(false);

        assertThrows(SubmissionNotFoundException.class, () -> service.deleteSubmission(1L));
        verify(submissions, never()).deleteById(anyLong());
    }

    @Test
    void filtersByStatusWhenGiven() {
        Submission submission = new Submission();
        submission.setStatus(SubmissionStatus.QUEUED);
        submission.setUser(mock(User.class));        // the response mapper reads these
        submission.setProblem(mock(Problem.class));
        when(submissions.findByStatus(SubmissionStatus.QUEUED)).thenReturn(List.of(submission));

        var result = service.getAllSubmissions(SubmissionStatus.QUEUED);

        assertEquals(1, result.size());
        assertEquals(SubmissionStatus.QUEUED, result.getFirst().status());
        verify(submissions, never()).findAll();
    }
}