package com.example.onlinetutor.repository;

import com.example.onlinetutor.model.Homework;
import com.example.onlinetutor.model.HomeworkResponse;
import com.example.onlinetutor.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HomeworkRepository extends JpaRepository<Homework, Long> {
    List<Homework> findByTeacher(User teacher);
    List<Homework> findByStudent(User student);
}
