package com.suzkoaleksey.electronicgradebook.model;

public class Grade {
    private Long id;
    private int value;
    private String discipline;

    public Grade(Long id, int value, String discipline) {
        this.id = id;
        this.value = value;
        this.discipline = discipline;
    }

    public Long getId() { return id; }
    public int getValue() { return value; }
    public String getDiscipline() { return discipline; }
}