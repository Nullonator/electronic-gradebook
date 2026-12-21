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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
                        .sorted(Comparator.comparing(Grade::getDate).reversed())
                        .toList();
            } else {
                students = Collections.emptyList();
                grades = Collections.emptyList();
            }
        } else {
            students = studentRepository.findAll();
            grades = gradeRepository.findAll().stream()
                    .sorted(Comparator.comparing(Grade::getDate).reversed())
                    .toList();
        }

        // Средний балл по каждому студенту (по предметам, округление до целых, затем до сотых)
        Map<Long, Double> averages = new HashMap<>();
        // Средний балл по каждому предмету для каждого студента (для отображения)
        Map<Long, Map<String, Integer>> subjectAverages = new HashMap<>();

        for (Student s : students) {
            List<Grade> studentGrades = grades.stream()
                    .filter(g -> g.getStudent() != null && g.getStudent().getId().equals(s.getId()))
                    .toList();

            // Группируем по предметам
            Map<String, List<Grade>> byDiscipline = studentGrades.stream()
                    .collect(Collectors.groupingBy(Grade::getDiscipline));

            Map<String, Integer> subjAvg = new HashMap<>();
            List<Integer> roundedAverages = new ArrayList<>();

            for (Map.Entry<String, List<Grade>> entry : byDiscipline.entrySet()) {
                double sum = entry.getValue().stream()
                        .mapToInt(Grade::getGradeValue)
                        .sum();
                double avg = sum / entry.getValue().size();
                int rounded = (int) Math.floor(avg + 0.5); // округление половины вверх
                subjAvg.put(entry.getKey(), rounded);
                roundedAverages.add(rounded);
            }

            double studentAvg = roundedAverages.stream()
                    .mapToInt(Integer::intValue)
                    .average()
                    .orElse(0.0);
            double studentAvgRounded = BigDecimal.valueOf(studentAvg)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();

            averages.put(s.getId(), studentAvgRounded);
            subjectAverages.put(s.getId(), subjAvg);
        }

        // Общий средний балл по журналу: среднее от всех предметных средних по всем студентам
        List<Integer> allSubjectAverages = new ArrayList<>();
        for (Map<String, Integer> map : subjectAverages.values()) {
            allSubjectAverages.addAll(map.values());
        }
        double overallAverage = allSubjectAverages.stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
        double overallAverageRounded = BigDecimal.valueOf(overallAverage)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();

        model.addAttribute("students", students);
        model.addAttribute("grades", grades);
        model.addAttribute("canEdit", isTeacher);
        model.addAttribute("currentUsername", username);
        model.addAttribute("averages", averages);
        model.addAttribute("subjectAverages", subjectAverages);
        model.addAttribute("overallAverage", overallAverageRounded);
        return "grades";
    }

    @PostMapping("/add-grade")
    public String addGrade(
            @RequestParam String discipline,
            @RequestParam int value,
            @RequestParam Long studentId,
            @RequestParam(required = false) String date) {

        Student student = studentRepository.findById(studentId).orElse(null);
        if (student != null) {
            LocalDate gradeDate = (date != null && !date.isEmpty())
                    ? LocalDate.parse(date)
                    : LocalDate.now();
            gradeRepository.save(new Grade(value, discipline, student, gradeDate));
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
            gradeRepository.findAll().stream()
                    .filter(g -> g.getStudent() != null && g.getStudent().getId().equals(id))
                    .forEach(g -> gradeRepository.deleteById(g.getId()));

            if (student.getUsername() != null && !student.getUsername().isEmpty()) {
                userRepository.findByUsername(student.getUsername())
                        .ifPresent(userRepository::delete);
            }

            studentRepository.deleteById(id);
        }
        return "redirect:/grades";
    }
}