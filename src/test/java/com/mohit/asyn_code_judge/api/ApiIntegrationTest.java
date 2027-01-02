package com.mohit.asyn_code_judge.api;

import com.jayway.jsonpath.JsonPath;
import com.mohit.asyn_code_judge.TestcontainersConfiguration;
import com.mohit.asyn_code_judge.repository.ProblemRepository;
import com.mohit.asyn_code_judge.repository.SubmissionRepository;
import com.mohit.asyn_code_judge.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ApiIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired SubmissionRepository submissions;
    @Autowired ProblemRepository problems;
    @Autowired UserRepository users;

    @BeforeEach
    void cleanDatabase() {
        submissions.deleteAll();
        problems.deleteAll();
        users.deleteAll();
    }

    private long createAndReturnId(String url, String json) throws Exception {
        String response = mockMvc.perform(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        Number id = JsonPath.read(response, "$.id");
        return id.longValue();
    }

    private long createUser() throws Exception {
        return createAndReturnId("/api/users", """
                {"username": "mohit", "email": "mohit@example.com"}
                """);
    }

    private String problemJson(String slug) {
        return """
                {"title": "Two Sum", "slug": "%s", "description": "Add two numbers",
                 "difficulty": "EASY", "timeLimitMs": 1000, "memoryLimitMb": 256}
                """.formatted(slug);
    }

    private long createProblem() throws Exception {
        return createAndReturnId("/api/problems", problemJson("two-sum"));
    }

    private String submissionJson(long userId, long problemId, String language, String sourceCode) {
        return """
            {"userId": %d, "problemId": %d, "language": "%s", "sourceCode": "%s"}
            """.formatted(userId, problemId, language, sourceCode);
    }

    private String testCaseJson(String input, String output, boolean sample) {
        return """
            {"input": "%s", "expectedOutput": "%s", "sample": %b}
            """.formatted(input, output, sample);
    }

    @Test
    void submissionIsQueuedAndCanBeFetched() throws Exception {
        long userId = createUser();
        long problemId = createProblem();
        String submission = submissionJson(userId, problemId, "Java", "class Main {}");

        String response = mockMvc.perform(post("/api/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submission))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("QUEUED"))
                .andExpect(jsonPath("$.language").value("java"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Number id = JsonPath.read(response, "$.id");
        long submissionId = id.longValue();

        mockMvc.perform(get("/api/submissions/" + submissionId))
                .andExpect(status().isOk());
    }

    @Test
    void duplicateSlugReturns409() throws Exception {
        long problemId = createProblem();

        mockMvc.perform(post("/api/problems")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(problemJson("two-sum")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Slug has already been taken"));
    }

    @Test
    void deletingAProblemWithSubmissionsReturns409() throws Exception {
        long userId = createUser();
        long problemId = createProblem();
        String submission = submissionJson(userId, problemId, "java", "class Main {}");

        mockMvc.perform(post("/api/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submission))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/problems/" + problemId))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/problems/" + problemId))
                .andExpect(status().isOk());
    }

    @Test
    void hiddenTestCasesAreNotListed() throws Exception {
        long problemId = createProblem();

        mockMvc.perform(post("/api/problems/" + problemId + "/test-cases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(testCaseJson("2 7 9", "9", true)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/problems/" + problemId + "/test-cases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(testCaseJson("3 5 8", "8", false)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/problems/" + problemId + "/test-cases"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].input").value("2 7 9"))
                .andExpect(jsonPath("$[0].expectedOutput").value("9"))
                .andExpect(jsonPath("$[?(@.input == '3 5 8')]").isEmpty());
    }

    @Test
    void invalidSubmissionReturns400AndSavesNothing() throws Exception {
        long userId = createUser();
        long problemId = createProblem();
        String submission = submissionJson(userId, problemId, "Ruby", "class MyClass {}");

        mockMvc.perform(post("/api/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submission))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ruby is not supported"));

        assertThat(submissions.count()).isZero();
    }

    @Test
    void submissionWithNullCharacterReturns400AndSavesNothing() throws Exception {
        long userId = createUser();
        long problemId = createProblem();

        String submission = submissionJson(userId, problemId, "java", "\\u0000Main {}");

        mockMvc.perform(post("/api/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submission))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("sourceCode must not contain the NUL character"));

        assertThat(submissions.count()).isZero();
    }

    @Test
    void usernameWithNullCharacterReturns400AndSavesNothing() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "a\\u0000b", "email": "nul@example.com"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Text fields cannot contain null characters"));

        assertThat(users.count()).isZero();
    }
}