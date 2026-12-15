
package com.smartassign.service;

import com.smartassign.Assignment;
import com.smartassign.Student;
import com.smartassign.repository.AssignmentRepository;
import com.smartassign.repository.StudentRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final StudentRepository studentRepository;

    public AssignmentService(
            AssignmentRepository assignmentRepository,
            StudentRepository studentRepository) {
        this.assignmentRepository = assignmentRepository;
        this.studentRepository = studentRepository;
    }

    public List<Assignment> getAssignments(Long studentId) {
        return assignmentRepository
                .findByStudentIdOrderByDueDateAsc(studentId);
    }

    public Assignment addAssignment(Assignment assignment,
                                    Long studentId) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                    new IllegalArgumentException("Student not found.")
                );

        assignment.setStudent(student);
        return assignmentRepository.save(assignment);
    }

    public void completeAssignment(Long id, Long studentId) {
        Assignment assignment = findOwnedAssignment(id, studentId);
        assignment.setCompleted(true);
        assignmentRepository.save(assignment);
    }

    public void deleteAssignment(Long id, Long studentId) {
        Assignment assignment = findOwnedAssignment(id, studentId);
        assignmentRepository.delete(assignment);
    }

    private Assignment findOwnedAssignment(Long id, Long studentId) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException("Assignment not found.")
                );

        if (!assignment.getStudent().getId().equals(studentId)) {
            throw new SecurityException("Access denied.");
        }

        return assignment;
    }
}

