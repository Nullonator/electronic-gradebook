package com.suzkoaleksey.electronicgradebook.repository;

import com.suzkoaleksey.electronicgradebook.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
}