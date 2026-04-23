package com.example.ubstestapplication.repository;

import com.example.ubstestapplication.repository.entity.UserEntity;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

@Profile("h2")
public interface JpaUserStore extends JpaRepository<UserEntity, String> {
}
