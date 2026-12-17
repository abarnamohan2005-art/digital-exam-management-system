package com.college.exammanagement.security;

import com.college.exammanagement.entity.Student;
import com.college.exammanagement.entity.User;
import com.college.exammanagement.repository.StudentRepository;
import com.college.exammanagement.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;

    public CustomUserDetailsService(UserRepository userRepository, StudentRepository studentRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        if (identifier == null || identifier.trim().isEmpty()) {
            throw new UsernameNotFoundException("Username or register number is required.");
        }
        String trimmed = identifier.trim();

        Optional<User> userOpt = userRepository.findByUsernameIgnoreCase(trimmed);
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByEmailIgnoreCase(trimmed);
        }
        if (userOpt.isEmpty()) {
            Optional<Student> studentOpt = studentRepository.findByRegisterNumberIgnoreCase(trimmed);
            if (studentOpt.isPresent() && studentOpt.get().getUser() != null) {
                userOpt = Optional.of(studentOpt.get().getUser());
            }
        }

        User user = userOpt.orElseThrow(() ->
                new UsernameNotFoundException("Invalid credentials for user: " + trimmed));

        return new CustomUserDetails(user);
    }
}
