package com.university.lost.found;

import com.university.lost.found.entity.User;
import com.university.lost.found.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            // Student
            User student = User.builder()
                    .name("John Student")
                    .email("student@university.com")
                    .password(passwordEncoder.encode("password123"))
                    .role(User.Role.STUDENT)
                    .build();
            userRepository.save(student);

            // Admin
            User admin = User.builder()
                    .name("Admin User")
                    .email("admin@university.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(User.Role.ADMIN)
                    .build();
            userRepository.save(admin);

            System.out.println("Sample users created.");
        }
    }
}