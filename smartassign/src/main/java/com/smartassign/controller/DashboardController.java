
package com.smartassign.controller;

import com.smartassign.Student;
import com.smartassign.service.AssignmentService;
import com.smartassign.service.StudentService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final StudentService studentService;
    private final AssignmentService assignmentService;

    public DashboardController(
            StudentService studentService,
            AssignmentService assignmentService) {
        this.studentService = studentService;
        this.assignmentService = assignmentService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {

        Student student = studentService.findByEmail(
                authentication.getName()
        );

        var assignments = assignmentService.getAssignments(student.getId());

        long total = assignments.size();
        long completed = assignments.stream()
                .filter(a -> a.isCompleted()).count();

        long overdue = assignments.stream()
                .filter(a -> !a.isCompleted())
                .filter(a -> a.getDueDate() != null)
                .filter(a -> a.getDueDate().isBefore(
                        java.time.LocalDate.now()))
                .count();

        model.addAttribute("student", student);
        model.addAttribute("assignments", assignments);
        model.addAttribute("total", total);
        model.addAttribute("completed", completed);
        model.addAttribute("pending", total - completed);
        model.addAttribute("overdue", overdue);

        return "dashboard";
    }
}
