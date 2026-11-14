package com.suzkoaleksey.electronicgradebook.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int gradeValue; // <--- ИЗМЕНЕНО: было value
    private String discipline;

    public Grade() {}

    public Grade(int gradeValue, String discipline) {
        this.gradeValue = gradeValue;
        this.discipline = discipline;
    }

    public Long getId() { return id; }

    // ИЗМЕНЕНО: методы теперь называются getGradeValue / setGradeValue
    public int getGradeValue() { return gradeValue; }
    public void setGradeValue(int gradeValue) { this.gradeValue = gradeValue; }

    public String getDiscipline() { return discipline; }
    public void setDiscipline(String discipline) { this.discipline = discipline; }
}