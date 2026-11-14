package com.suzkoaleksey.electronicgradebook.repository;

import com.suzkoaleksey.electronicgradebook.model.Grade;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GradeRepository extends JpaRepository<Grade, Long> {
}