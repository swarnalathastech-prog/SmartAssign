
package com.smartassign.repository;

import com.smartassign.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByStudentIdOrderByDueDateAsc(Long studentId);

    List<Assignment> findByStudentIdAndCompleted(Long studentId, boolean completed);

    long countByStudentId(Long studentId);

    long countByStudentIdAndCompleted(Long studentId, boolean completed);
}

