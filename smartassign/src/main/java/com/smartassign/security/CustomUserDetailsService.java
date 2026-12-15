
package com.smartassign.security;

import com.smartassign.repository.StudentRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final StudentRepository studentRepository;

    public CustomUserDetailsService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        String normalizedEmail = email.trim().toLowerCase();

        var student = studentRepository.findByEmail(normalizedEmail)
                .orElseThrow(() ->
                    new UsernameNotFoundException("Student not found: " + normalizedEmail)
                );

        return User.withUsername(student.getEmail())
                .password(student.getPassword())
                .roles("STUDENT")
                .build();
    }
}

