package com.suzkoaleksey.electronicgradebook.controller;

import com.suzkoaleksey.electronicgradebook.model.Grade;
import com.suzkoaleksey.electronicgradebook.model.Student;
import com.suzkoaleksey.electronicgradebook.repository.GradeRepository;
import com.suzkoaleksey.electronicgradebook.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class GradebookController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private GradeRepository gradeRepository;

    @GetMapping("/grades")
    public String showGrades(Model model) {
        List<Student> students = studentRepository.findAll();
        model.addAttribute("students", students);
        model.addAttribute("grades", gradeRepository.findAll());
        return "grades";
    }

    @PostMapping("/add-grade")
    public String addGrade(
            @RequestParam String discipline,
            @RequestParam int value,
            @RequestParam Long studentId) {

        Student student = studentRepository.findById(studentId).orElse(null);
        if (student != null) {
            gradeRepository.save(new Grade(value, discipline, student));
        }
        return "redirect:/grades";
    }

    @PostMapping("/add-student")
    public String addStudent(@RequestParam String fullName) {
        if (fullName != null && !fullName.trim().isEmpty()) {
            studentRepository.save(new Student(fullName));
        }
        return "redirect:/grades";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
}