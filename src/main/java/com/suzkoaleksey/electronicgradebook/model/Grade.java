package com.suzkoaleksey.electronicgradebook.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int gradeValue;
    private String discipline;

    @ManyToOne
    private Student student;

    public Grade() {}

    public Grade(int gradeValue, String discipline, Student student) {
        this.gradeValue = gradeValue;
        this.discipline = discipline;
        this.student = student;
    }

    public Long getId() { return id; }
    public int getGradeValue() { return gradeValue; }
    public String getDiscipline() { return discipline; }
    public Student getStudent() { return student; }

    public void setId(Long id) { this.id = id; }
    public void setGradeValue(int gradeValue) { this.gradeValue = gradeValue; }
    public void setDiscipline(String discipline) { this.discipline = discipline; }
    public void setStudent(Student student) { this.student = student; }
}