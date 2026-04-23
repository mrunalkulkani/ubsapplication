package com.example.ubstestapplication.repository;

import com.example.ubstestapplication.model.User;

import java.util.List;

public interface UserRepository {

    void save(User user);

    List<User> findAll();
}
