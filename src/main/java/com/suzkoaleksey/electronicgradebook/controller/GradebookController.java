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
        List<Grade> grades = gradeRepository.findAll();

        if (students.isEmpty()) {
            Student defaultStudent = new Student("Иванов Иван");
            studentRepository.save(defaultStudent);
            students = studentRepository.findAll();
        }

        model.addAttribute("student", students.get(0));
        model.addAttribute("grades", grades);

        return "grades";
    }

    @PostMapping("/add-grade")
    public String addGrade(@RequestParam String discipline, @RequestParam int value) {
        // Создаем оценку с новым параметром
        Grade newGrade = new Grade(value, discipline);
        gradeRepository.save(newGrade);
        return "redirect:/grades";
    }
}