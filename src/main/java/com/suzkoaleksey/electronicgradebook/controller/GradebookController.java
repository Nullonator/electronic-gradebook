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
import java.util.LinkedHashMap;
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
    public String showGrades(
            @RequestParam(required = false) String studentSearch,
            @RequestParam(required = false) String disciplineSearch,
            Model model) {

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

        // Поиск по студенту (только для не-студентов)
        if (!isStudent) {
            String qs = (studentSearch == null) ? "" : studentSearch.trim().toLowerCase();
            if (!qs.isEmpty()) {
                students = students.stream()
                        .filter(s -> s.getFullName().toLowerCase().contains(qs)
                                || (s.getUsername() != null && s.getUsername().toLowerCase().contains(qs)))
                        .toList();
            }

            String qd = (disciplineSearch == null) ? "" : disciplineSearch.trim().toLowerCase();
            if (!qd.isEmpty()) {
                grades = grades.stream()
                        .filter(g -> g.getDiscipline().toLowerCase().contains(qd))
                        .toList();
            }
        }

        // Средние по предметам и студентам
        Map<Long, Double> averages = new HashMap<>();
        Map<Long, Map<String, Integer>> subjectAverages = new HashMap<>();

        for (Student s : students) {
            List<Grade> studentGrades = grades.stream()
                    .filter(g -> g.getStudent() != null && g.getStudent().getId().equals(s.getId()))
                    .toList();

            Map<String, List<Grade>> byDiscipline = studentGrades.stream()
                    .collect(Collectors.groupingBy(Grade::getDiscipline));

            Map<String, Integer> subjAvg = new HashMap<>();
            List<Integer> roundedAverages = new ArrayList<>();

            for (Map.Entry<String, List<Grade>> entry : byDiscipline.entrySet()) {
                double sum = entry.getValue().stream().mapToInt(Grade::getGradeValue).sum();
                double avg = sum / entry.getValue().size();
                int rounded = (int) Math.floor(avg + 0.5);
                subjAvg.put(entry.getKey(), rounded);
                roundedAverages.add(rounded);
            }

            double studentAvg = roundedAverages.stream().mapToInt(Integer::intValue).average().orElse(0.0);
            double studentAvgRounded = BigDecimal.valueOf(studentAvg)
                    .setScale(2, RoundingMode.HALF_UP).doubleValue();

            averages.put(s.getId(), studentAvgRounded);
            subjectAverages.put(s.getId(), subjAvg);
        }

        // Список предметов
        List<String> disciplines = grades.stream()
                .map(Grade::getDiscipline)
                .distinct()
                .sorted()
                .toList();

        // Сводная таблица
        List<Map<String, Object>> summaryRows = new ArrayList<>();
        for (Student s : students) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("student", s);
            row.put("average", averages.get(s.getId()));

            List<Map<String, Object>> cells = new ArrayList<>();
            for (String d : disciplines) {
                List<Integer> values = grades.stream()
                        .filter(g -> g.getStudent() != null
                                && g.getStudent().getId().equals(s.getId())
                                && g.getDiscipline().equals(d))
                        .map(Grade::getGradeValue)
                        .toList();

                Map<String, Object> cell = new LinkedHashMap<>();
                cell.put("discipline", d);
                cell.put("values", values);
                cell.put("isEmpty", values.isEmpty());
                cells.add(cell);
            }
            row.put("cells", cells);
            summaryRows.add(row);
        }

        // Общий средний
        List<Integer> allSubjectAverages = new ArrayList<>();
        for (Map<String, Integer> map : subjectAverages.values()) {
            allSubjectAverages.addAll(map.values());
        }
        double overall = allSubjectAverages.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        double overallRounded = BigDecimal.valueOf(overall).setScale(2, RoundingMode.HALF_UP).doubleValue();

        model.addAttribute("students", students);
        model.addAttribute("grades", grades);
        model.addAttribute("canEdit", isTeacher);
        model.addAttribute("isStudent", isStudent);
        model.addAttribute("currentUsername", username);
        model.addAttribute("averages", averages);
        model.addAttribute("subjectAverages", subjectAverages);
        model.addAttribute("overallAverage", overallRounded);
        model.addAttribute("disciplines", disciplines);
        model.addAttribute("summaryRows", summaryRows);
        model.addAttribute("studentSearch", studentSearch);
        model.addAttribute("disciplineSearch", disciplineSearch);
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