package com.example.onlinetutor.repository;

import com.example.onlinetutor.model.Grade;
import com.example.onlinetutor.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GradeRepository extends JpaRepository<Grade, Long> {
    List<Grade> findByStudent(User student);
    List<Grade> findByTeacher(User teacher);
}