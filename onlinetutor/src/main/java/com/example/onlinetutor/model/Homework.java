package com.example.onlinetutor.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "homeworks")
public class Homework {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    private String subject;
    private String description;
    private LocalDate dueDate;
    private boolean completed;

    @ManyToOne
    private User teacher;

    @ManyToOne
    private User student;

    @OneToOne(cascade = CascadeType.ALL)
    private HomeworkResponse response;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public User getTeacher() {
        return teacher;
    }

    public void setTeacher(User teacher) {
        this.teacher = teacher;
    }

    public User getStudent() {
        return student;
    }

    public void setStudent(User student) {
        this.student = student;
    }

    public HomeworkResponse getResponse() {
        return response;
    }

    public void setResponse(HomeworkResponse response) {
        this.response = response;
    }

    public boolean isOverdue() {
        return LocalDate.now().isAfter(dueDate) && !completed;
    }

    @Override
    public String toString() {
        return "Homework{" +
                "id=" + id +
                ", subject='" + subject + '\'' +
                ", dueDate=" + dueDate +
                ", completed=" + completed +
                '}';
    }
}
