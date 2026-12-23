package com.mohit.asyn_code_judge.controller;

import com.mohit.asyn_code_judge.dto.CreateProblemRequest;
import com.mohit.asyn_code_judge.dto.ProblemResponse;
import com.mohit.asyn_code_judge.entity.Problem;
import com.mohit.asyn_code_judge.service.ProblemService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/problems")
public class ProblemController {

    private final ProblemService service;

    public ProblemController(ProblemService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ProblemResponse> create(@Valid @RequestBody CreateProblemRequest req) {
        Problem saved = service.create(req);
        URI location = URI.create("/api/problems/" + saved.getId());
        return ResponseEntity.created(location).body(ProblemResponse.from(saved));
    }

    @GetMapping
    public List<ProblemResponse> list() {
        return service.findAll().stream().map(ProblemResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ProblemResponse get(@PathVariable Long id) {
        return ProblemResponse.from(service.findById(id));
    }

    @PutMapping("/{id}")
    public ProblemResponse update(@PathVariable Long id, @Valid @RequestBody CreateProblemRequest req) {
        return ProblemResponse.from(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}