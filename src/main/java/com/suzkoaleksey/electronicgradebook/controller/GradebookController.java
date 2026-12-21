package com.suzkoaleksey.electronicgradebook.controller;

import com.suzkoaleksey.electronicgradebook.model.Grade;
import com.suzkoaleksey.electronicgradebook.model.Student;
import com.suzkoaleksey.electronicgradebook.model.User;
import com.suzkoaleksey.electronicgradebook.repository.GradeRepository;
import com.suzkoaleksey.electronicgradebook.repository.StudentRepository;
import com.suzkoaleksey.electronicgradebook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collections;
import java.util.List;

@Controller
public class GradebookController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/grades")
    public String showGrades(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        boolean isTeacher = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"));
        boolean isStudent = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));

        List<Student> students;
        List<Grade> grades;

        if (isStudent) {
            Student me = studentRepository.findByUsername(username).orElse(null);
            if (me != null) {
                students = List.of(me);
                grades = gradeRepository.findAll().stream()
                        .filter(g -> g.getStudent() != null && g.getStudent().getId().equals(me.getId()))
                        .toList();
            } else {
                students = Collections.emptyList();
                grades = Collections.emptyList();
            }
        } else {
            students = studentRepository.findAll();
            grades = gradeRepository.findAll();
        }

        model.addAttribute("students", students);
        model.addAttribute("grades", grades);
        model.addAttribute("canEdit", isTeacher);
        model.addAttribute("currentUsername", username);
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
    public String addStudent(
            @RequestParam String fullName,
            @RequestParam String studentUsername,
            @RequestParam String studentPassword) {
        if (fullName != null && !fullName.trim().isEmpty()
                && studentUsername != null && !studentUsername.trim().isEmpty()
                && studentPassword != null && !studentPassword.trim().isEmpty()
                && studentRepository.findByUsername(studentUsername).isEmpty()
                && userRepository.findByUsername(studentUsername).isEmpty()) {
            studentRepository.save(new Student(fullName, studentUsername));
            userRepository.save(new User(studentUsername, studentPassword, "STUDENT"));
        }
        return "redirect:/grades";
    }

    @PostMapping("/delete-grade/{id}")
    public String deleteGrade(@PathVariable Long id) {
        gradeRepository.deleteById(id);
        return "redirect:/grades";
    }

    @PostMapping("/delete-student/{id}")
    public String deleteStudent(@PathVariable Long id) {
        Student student = studentRepository.findById(id).orElse(null);
        if (student != null) {
            // Удаляем оценки студента
            gradeRepository.findAll().stream()
                    .filter(g -> g.getStudent() != null && g.getStudent().getId().equals(id))
                    .forEach(g -> gradeRepository.deleteById(g.getId()));

            // Удаляем учётную запись пользователя, если логин был
            if (student.getUsername() != null && !student.getUsername().isEmpty()) {
                userRepository.findByUsername(student.getUsername())
                        .ifPresent(userRepository::delete);
            }

            // Удаляем самого студента
            studentRepository.deleteById(id);
        }
        return "redirect:/grades";
    }
}