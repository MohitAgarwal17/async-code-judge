
package com.mohit.asyn_code_judge.service;

import com.mohit.asyn_code_judge.dto.CreateTestCaseRequest;
import com.mohit.asyn_code_judge.entity.Problem;
import com.mohit.asyn_code_judge.entity.TestCase;
import com.mohit.asyn_code_judge.exception.TestCaseNotFoundException;
import com.mohit.asyn_code_judge.repository.TestCaseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestCaseServiceTest {

    @Mock TestCaseRepository repository;
    @Mock ProblemService problemService;

    @InjectMocks TestCaseService service;

    @Test
    void updateChangesAllFields() {
        Long problemId = 1L;
        Long id = 10L;

        Problem problem = mock(Problem.class);
        TestCase testCase = new TestCase(problem, "old input", "old output", true);

        CreateTestCaseRequest request = new CreateTestCaseRequest("new input", "new output", false);

        when(repository.findByIdAndProblemId(id, problemId)).thenReturn(Optional.of(testCase));

        service.update(problemId, id, request);

        assertEquals("new input", testCase.getInput());
        assertEquals("new output", testCase.getExpectedOutput());
        assertFalse(testCase.isSample());
    }

    @Test
    void updateThroughWrongProblemThrows() {
        Long problemId = 2L;
        Long id = 10L;

        CreateTestCaseRequest request = new CreateTestCaseRequest("new input", "new output", false);

        when(repository.findByIdAndProblemId(id, problemId)).thenReturn(Optional.empty());

        assertThrows(TestCaseNotFoundException.class, () -> service.update(problemId, id, request));

        verify(repository, never()).save(any(TestCase.class));
    }

    @Test
    void deleteThroughWrongProblemDeletesNothing() {
        Long problemId = 2L;
        Long id = 10L;

        when(repository.findByIdAndProblemId(id, problemId)).thenReturn(Optional.empty());

        assertThrows(TestCaseNotFoundException.class, () -> service.delete(problemId, id));

        verify(repository, never()).delete(any(TestCase.class));
    }
}
