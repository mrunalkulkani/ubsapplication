package com.example.ubstestapplication.service;

import com.example.ubstestapplication.factory.ParserFactory;
import com.example.ubstestapplication.model.User;
import com.example.ubstestapplication.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class UserService {

    private final ParserFactory factory;
    private final UserRepository userRepository;

    public UserService(ParserFactory factory, UserRepository userRepository) {
        this.factory = factory;
        this.userRepository = userRepository;
    }

    public User process(String type, String input) {
        User user = factory.getParser(type).parse(input);
        validate(user);
        userRepository.save(user);
        return user;
    }

    public List<User> exportAll() {
        return userRepository.findAll();
    }

    private void validate(User user) {
        if (!StringUtils.hasText(user.getUsername())) {
            throw new IllegalArgumentException("Username is required");
        }
        if (!StringUtils.hasText(user.getEmail())) {
            throw new IllegalArgumentException("Email is required");
        }
        if (user.getAddress() == null) {
            throw new IllegalArgumentException("Address is required");
        }
        if (!StringUtils.hasText(user.getAddress().getStreet())
                || !StringUtils.hasText(user.getAddress().getCity())
                || !StringUtils.hasText(user.getAddress().getCountry())) {
            throw new IllegalArgumentException("Street, city and country are required");
        }
    }
}
