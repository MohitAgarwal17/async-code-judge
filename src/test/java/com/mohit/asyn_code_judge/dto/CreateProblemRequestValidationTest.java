package com.mohit.asyn_code_judge.dto;

import com.mohit.asyn_code_judge.entity.Difficulty;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class CreateProblemRequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll   // once for the whole class, so it must be static; the factory is costly to build
    static void openValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll    // once, after all tests: release it
    static void closeValidator() {
        factory.close();
    }

    // Names of the fields that broke a rule
    private Set<String> invalidFields(CreateProblemRequest request) {
        return validator.validate(request).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    private CreateProblemRequest request(String title, String slug,
                                         Integer timeLimitMs, Integer memoryLimitMb) {
        return new CreateProblemRequest(title, slug, "Add two numbers",
                Difficulty.EASY, timeLimitMs, memoryLimitMb);
    }

    @Test
    void acceptsAValidRequest() {
        assertEquals(Set.of(), invalidFields(request("Two Sum", "two-sum", 1000, 256)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"two-sum", "a", "3sum"})
    void acceptsGoodSlugs(String slug) {
        assertEquals(Set.of(), invalidFields(request("Two Sum", slug, 1000, 256)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Two-Sum", "two--sum", "-two", "two-", "two_sum", "two sum"})
    void rejectsBadSlugs(String slug) {
        assertEquals(Set.of("slug"), invalidFields(request("Two Sum", slug, 1000, 256)));
    }

    @Test
    void acceptsTitleOfExactly200Characters() {
        assertEquals(Set.of(), invalidFields(request("a".repeat(200), "two-sum", 1000, 256)));
    }

    @Test
    void rejectsTitleOf201Characters() {
        assertEquals(Set.of("title"), invalidFields(request("a".repeat(201), "two-sum", 1000, 256)));
    }

    @Test
    void rejectsMissingLimits() {
        assertEquals(Set.of("timeLimitMs", "memoryLimitMb"),
                invalidFields(request("Two Sum", "two-sum", null, null)));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositiveLimits(int limit) {
        assertEquals(Set.of("timeLimitMs", "memoryLimitMb"),
                invalidFields(request("Two Sum", "two-sum", limit, limit)));
    }
}