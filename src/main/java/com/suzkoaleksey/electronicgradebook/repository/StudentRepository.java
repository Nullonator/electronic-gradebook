package com.suzkoaleksey.electronicgradebook.repository;

import com.suzkoaleksey.electronicgradebook.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUsername(String username);
}