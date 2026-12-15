
package com.smartassign.controller;

import com.smartassign.Assignment;
import com.smartassign.Student;
import com.smartassign.service.AssignmentService;
import com.smartassign.service.StudentService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Controller
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final StudentService studentService;

    public AssignmentController(
            AssignmentService assignmentService,
            StudentService studentService) {

        this.assignmentService = assignmentService;
        this.studentService = studentService;
    }

    // Get currently logged-in student
    private Student getLoggedInStudent(
            Authentication authentication) {

        return studentService.findByEmail(authentication.getName());
    }

    // Display assignments
    @GetMapping("/assignments")
    public String showAssignments(
            Authentication authentication,
            Model model) {

        Student student = getLoggedInStudent(authentication);

        List<Assignment> allAssignments =
                assignmentService.getAssignments(student.getId());

        List<Assignment> pendingAssignments =
                allAssignments.stream()
                        .filter(a -> !a.isCompleted())
                        .sorted(
                            Comparator.comparing(
                                Assignment::getDueDate,
                                Comparator.nullsLast(
                                    Comparator.naturalOrder()
                                )
                            ).thenComparingInt(
                                a -> priorityOrder(a.getPriority())
                            )
                        )
                        .toList();

        List<Assignment> completedAssignments =
                allAssignments.stream()
                        .filter(Assignment::isCompleted)
                        .sorted(
                            Comparator.comparing(
                                Assignment::getDueDate,
                                Comparator.nullsLast(
                                    Comparator.naturalOrder()
                                )
                            )
                        )
                        .toList();

        model.addAttribute("pendingAssignments", pendingAssignments);
        model.addAttribute("completedAssignments", completedAssignments);

        model.addAttribute("total", allAssignments.size());
        model.addAttribute("completed", completedAssignments.size());
        model.addAttribute("pending", pendingAssignments.size());

        return "assignments";
    }

    // Priority sorting
    private int priorityOrder(String priority) {

        if ("High".equalsIgnoreCase(priority)) {
            return 1;
        }

        if ("Medium".equalsIgnoreCase(priority)) {
            return 2;
        }

        if ("Low".equalsIgnoreCase(priority)) {
            return 3;
        }

        return 4;
    }

    // Add new assignment
    @PostMapping("/assignments")
    public String addAssignment(
            @RequestParam String title,
            @RequestParam String subject,
            @RequestParam LocalDate dueDate,
            @RequestParam String difficulty,
            @RequestParam String priority,
            @RequestParam Integer estimatedHours,
            @RequestParam(required = false) String description,
            Authentication authentication) {

        if (!List.of("High", "Medium", "Low").contains(priority)) {
            throw new IllegalArgumentException("Invalid priority.");
        }

        if (dueDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Deadline cannot be in the past."
            );
        }

        if (estimatedHours < 1) {
            throw new IllegalArgumentException(
                    "Estimated hours must be at least 1."
            );
        }

        Student student = getLoggedInStudent(authentication);

        Assignment assignment = new Assignment();

        assignment.setTitle(title);
        assignment.setSubject(subject);
        assignment.setDueDate(dueDate);
        assignment.setDifficulty(difficulty);
        assignment.setPriority(priority);
        assignment.setEstimatedHours(estimatedHours);
        assignment.setDescription(description);

        assignmentService.addAssignment(
                assignment, student.getId()
        );

        return "redirect:/assignments";
    }

    // Mark assignment as completed
    @PostMapping("/assignments/{id}/complete")
    public String completeAssignment(
            @PathVariable Long id,
            Authentication authentication) {

        Student student = getLoggedInStudent(authentication);

        assignmentService.completeAssignment(
                id, student.getId()
        );

        return "redirect:/assignments";
    }

    // Delete assignment
    @PostMapping("/assignments/{id}/delete")
    public String deleteAssignment(
            @PathVariable Long id,
            Authentication authentication) {

        Student student = getLoggedInStudent(authentication);

        assignmentService.deleteAssignment(
                id, student.getId()
        );

        return "redirect:/assignments";
    }
}
