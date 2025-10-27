package com.example.onlinetutor.repository;

import com.example.onlinetutor.model.Homework;
import com.example.onlinetutor.model.HomeworkResponse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HomeworkResponseRepository extends JpaRepository<HomeworkResponse, Long> {
    Optional<HomeworkResponse> findByHomework(Homework homework);
}