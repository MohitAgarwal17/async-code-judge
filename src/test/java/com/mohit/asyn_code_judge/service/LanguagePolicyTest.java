package com.mohit.asyn_code_judge.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LanguagePolicyTest {

    private LanguagePolicy policy;

    @BeforeEach
    void setUp() {
        policy = new LanguagePolicy(List.of("java", "c++", "python", "javascript"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"java", "c++", "python", "javascript"})
    void acceptsConfiguredLanguages(String language) {
        assertTrue(policy.isSupported(language));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ruby", "Java", " java", ""})
    void rejectsAnythingElse(String language) {
        assertFalse(policy.isSupported(language));
    }

    @Test
    void handlesNullLanguage() {
        assertThrows(NullPointerException.class, () -> policy.isSupported(null));
    }

    @Test
    void rejectsEverythingWhenNothingIsConfigured() {
        LanguagePolicy empty = new LanguagePolicy(List.of());
        assertFalse(empty.isSupported("java"));
    }
}