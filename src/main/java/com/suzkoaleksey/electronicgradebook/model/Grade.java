package com.suzkoaleksey.electronicgradebook.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;

@Entity
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int gradeValue;
    private String discipline;
    private LocalDate date;

    @ManyToOne
    private Student student;

    public Grade() {}

    public Grade(int gradeValue, String discipline, Student student) {
        this.gradeValue = gradeValue;
        this.discipline = discipline;
        this.student = student;
        this.date = LocalDate.now();
    }

    public Grade(int gradeValue, String discipline, Student student, LocalDate date) {
        this.gradeValue = gradeValue;
        this.discipline = discipline;
        this.student = student;
        this.date = date;
    }

    public Long getId() { return id; }
    public int getGradeValue() { return gradeValue; }
    public String getDiscipline() { return discipline; }
    public Student getStudent() { return student; }
    public LocalDate getDate() { return date; }

    public void setId(Long id) { this.id = id; }
    public void setGradeValue(int gradeValue) { this.gradeValue = gradeValue; }
    public void setDiscipline(String discipline) { this.discipline = discipline; }
    public void setStudent(Student student) { this.student = student; }
    public void setDate(LocalDate date) { this.date = date; }
}