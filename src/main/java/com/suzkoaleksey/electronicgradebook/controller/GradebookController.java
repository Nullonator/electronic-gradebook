package com.suzkoaleksey.electronicgradebook.controller;

import com.suzkoaleksey.electronicgradebook.model.Grade;
import com.suzkoaleksey.electronicgradebook.model.Student;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Arrays;
import java.util.List;

@Controller
public class GradebookController {

    @GetMapping("/grades")
    public String showGrades(Model model) {
        // Фейковые данные для проверки
        Student student = new Student(1L, "Иванов Иван");
        List<Grade> grades = Arrays.asList(
                new Grade(1L, 5, "Математика"),
                new Grade(2L, 4, "Физика")
        );

        // Передаем данные в HTML
        model.addAttribute("student", student);
        model.addAttribute("grades", grades);

        // Возвращаем имя HTML-файла
        return "grades";
    }
}