package com.mohit.asyn_code_judge.service;

import com.mohit.asyn_code_judge.dto.CreateUserRequest;
import com.mohit.asyn_code_judge.entity.Problem;
import com.mohit.asyn_code_judge.entity.User;
import com.mohit.asyn_code_judge.exception.ProblemNotFoundException;
import com.mohit.asyn_code_judge.exception.UserNotFoundException;
import com.mohit.asyn_code_judge.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User create(CreateUserRequest req) {
        return userRepository.save(new User(req.username(), req.email()));
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public User update(Long id, CreateUserRequest req) {
        User user = findById(id);
        user.setEmail(req.email());
        user.setUsername(req.username());
        return user;
    }

    @Transactional
    public void delete(Long id) {
        User user = findById(id);
        userRepository.delete(user);
    }
}