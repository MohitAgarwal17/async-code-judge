package com.mohit.asyn_code_judge.repository;

import com.mohit.asyn_code_judge.TestcontainersConfiguration;
import com.mohit.asyn_code_judge.entity.Difficulty;
import com.mohit.asyn_code_judge.entity.Problem;
import com.mohit.asyn_code_judge.entity.TestCase;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class TestCaseRepositoryTest {

    @Autowired TestCaseRepository testCases;
    @Autowired ProblemRepository problems;
    @Autowired EntityManager entityManager;

    private Problem first;
    private Problem second;

    @BeforeEach
    void setUp() {
        first = problems.save(new Problem("Two Sum", "two-sum", "d", Difficulty.EASY, 1000, 256));
        second = problems.save(new Problem("Three Sum", "three-sum", "d", Difficulty.MEDIUM, 1000, 256));
        testCases.save(new TestCase(first, "2 7 9", "9", true));
        testCases.save(new TestCase(first, "3 4 5", "9", false));
        testCases.save(new TestCase(second, "1 2 3", "6", true));
    }

    @Test
    void returnsOnlySamplesOfTheRequestedProblem() {
        var inputs = testCases.findByProblemIdAndSampleTrue(first.getId()).stream().map(TestCase::getInput).toList();
        assertEquals(List.of("2 7 9"), inputs);
    }

    @Test
    void doesNotFindATestCaseThroughTheWrongProblem() {
        TestCase testCase = testCases.findByProblemIdAndSampleTrue(first.getId()).getFirst();

        assertTrue(testCases.findByIdAndProblemId(testCase.getId(), second.getId()).isEmpty());
        assertTrue(testCases.findByIdAndProblemId(testCase.getId(), first.getId()).isPresent());
    }

    @Test
    void deletingAProblemDeletesItsTestCases() {
        entityManager.clear();

        problems.deleteById(first.getId());
        problems.flush();

        assertEquals(1, testCases.count());
    }
}