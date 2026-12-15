
package com.smartassign.service;

import com.smartassign.Student;
import com.smartassign.repository.StudentRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder) {

        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register a new student
    public Student registerStudent(
            String fullName,
            String email,
            String password) {

        String normalizedEmail = email.trim().toLowerCase();

        if (studentRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "Email is already registered."
            );
        }

        if (password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        Student student = new Student();

        student.setFullName(fullName.trim());
        student.setEmail(normalizedEmail);

        // Encrypt password before saving
        student.setPassword(passwordEncoder.encode(password));

        return studentRepository.save(student);
    }

    // Find student using email
    public Student findByEmail(String email) {

        String normalizedEmail = email.trim().toLowerCase();

        return studentRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found.")
                );
    }
}


