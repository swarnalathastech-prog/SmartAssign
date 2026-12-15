
package com.smartassign.controller;

import com.smartassign.Student;
import com.smartassign.Assignment;
import com.smartassign.service.StudentService;
import com.smartassign.service.AssignmentService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.List;

@Controller
public class ProgressController {

    private final StudentService studentService;
    private final AssignmentService assignmentService;

    public ProgressController(
            StudentService studentService,
            AssignmentService assignmentService) {
        this.studentService = studentService;
        this.assignmentService = assignmentService;
    }

    @GetMapping("/progress")
    public String showProgress(
            Authentication authentication,
            Model model) {

        Student student = studentService.findByEmail(
                authentication.getName());

        List<Assignment> assignments =
                assignmentService.getAssignments(student.getId());

        long total = assignments.size();

        long completed = assignments.stream()
                .filter(Assignment::isCompleted)
                .count();

        long overdue = assignments.stream()
                .filter(a -> !a.isCompleted())
                .filter(a -> a.getDueDate() != null)
                .filter(a -> a.getDueDate().isBefore(LocalDate.now()))
                .count();

        model.addAttribute("total", total);
        model.addAttribute("completed", completed);
        model.addAttribute("pending", total - completed);
        model.addAttribute("overdue", overdue);

        return "progress";
    }
}

