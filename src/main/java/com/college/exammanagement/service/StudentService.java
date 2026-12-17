package com.college.exammanagement.service;

import com.college.exammanagement.dto.PasswordChangeDto;
import com.college.exammanagement.dto.ProfileUpdateDto;
import com.college.exammanagement.dto.StudentFormDto;
import com.college.exammanagement.dto.StudentSignupDto;
import com.college.exammanagement.entity.Department;
import com.college.exammanagement.entity.Role;
import com.college.exammanagement.entity.Student;
import com.college.exammanagement.entity.User;
import com.college.exammanagement.repository.DepartmentRepository;
import com.college.exammanagement.repository.StudentRepository;
import com.college.exammanagement.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository,
                          DepartmentRepository departmentRepository,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Student> findAll() {
        return studentRepository.findAllWithDetails();
    }

    @Transactional(readOnly = true)
    public List<Student> searchAndFilter(String keyword, Long deptId, Integer semester) {
        return studentRepository.searchAndFilter(keyword, deptId, semester);
    }

    @Transactional(readOnly = true)
    public Student findById(Long id) {
        return studentRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Student findByUsername(String username) {
        return studentRepository.findByUsernameWithDetails(username)
                .orElseThrow(() -> new IllegalArgumentException("Student profile not found for user: " + username));
    }

    @Transactional
    public Student registerStudentFromSignup(StudentSignupDto dto) {
        if (dto.getDepartmentId() == null) {
            throw new IllegalArgumentException("Please select your department.");
        }
        if (dto.getPassword() == null || dto.getPassword().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Password and confirmation password do not match.");
        }

        StudentFormDto form = new StudentFormDto();
        form.setRegisterNumber(dto.getRegisterNumber());
        form.setName(dto.getName());
        form.setEmail(dto.getEmail());
        form.setPhoneNumber(dto.getPhoneNumber());
        form.setDepartmentId(dto.getDepartmentId());
        form.setYearOfStudy(dto.getYearOfStudy() != null ? dto.getYearOfStudy() : 1);
        form.setSemester(dto.getSemester() != null ? dto.getSemester() : 1);
        form.setDateOfBirth(dto.getDateOfBirth());
        form.setUsername(dto.getUsername());
        form.setPassword(dto.getPassword());
        form.setActive(true);
        return createStudent(form);
    }

    @Transactional
    public Student createStudent(StudentFormDto dto) {
        String regNo = dto.getRegisterNumber() != null ? dto.getRegisterNumber().trim().toUpperCase() : "";
        String email = dto.getEmail() != null ? dto.getEmail().trim().toLowerCase() : "";
        String username = (dto.getUsername() != null && !dto.getUsername().trim().isEmpty())
                ? dto.getUsername().trim()
                : regNo;

        if (regNo.isEmpty() || dto.getName() == null || dto.getName().trim().isEmpty() || email.isEmpty()) {
            throw new IllegalArgumentException("Register number, name, and email are required.");
        }
        if (dto.getPassword() == null || dto.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required when creating a student account.");
        }
        if (studentRepository.existsByRegisterNumberIgnoreCase(regNo)) {
            throw new IllegalArgumentException("Register number '" + regNo + "' already exists.");
        }
        if (studentRepository.existsByEmailIgnoreCase(email) || userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email '" + email + "' is already registered.");
        }
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalArgumentException("Username '" + username + "' is already taken.");
        }

        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new IllegalArgumentException("Selected department does not exist."));

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(dto.getName().trim());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(Role.STUDENT);
        user.setActive(dto.isActive());

        Student student = new Student();
        student.setRegisterNumber(regNo);
        student.setName(dto.getName().trim());
        student.setEmail(email);
        student.setPhoneNumber(dto.getPhoneNumber());
        student.setDepartment(department);
        student.setYearOfStudy(dto.getYearOfStudy());
        student.setSemester(dto.getSemester());
        student.setDateOfBirth(dto.getDateOfBirth());
        student.setActive(dto.isActive());
        student.setUser(user);

        return studentRepository.save(student);
    }

    @Transactional
    public Student updateStudent(Long id, StudentFormDto dto) {
        Student existing = findById(id);
        String regNo = dto.getRegisterNumber() != null ? dto.getRegisterNumber().trim().toUpperCase() : "";
        String email = dto.getEmail() != null ? dto.getEmail().trim().toLowerCase() : "";

        if (!existing.getRegisterNumber().equalsIgnoreCase(regNo)
                && studentRepository.existsByRegisterNumberIgnoreCase(regNo)) {
            throw new IllegalArgumentException("Register number '" + regNo + "' already exists.");
        }
        if (!existing.getEmail().equalsIgnoreCase(email)
                && (studentRepository.existsByEmailIgnoreCase(email) || userRepository.existsByEmailIgnoreCase(email))) {
            throw new IllegalArgumentException("Email '" + email + "' is already registered.");
        }

        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new IllegalArgumentException("Selected department does not exist."));

        existing.setRegisterNumber(regNo);
        existing.setName(dto.getName().trim());
        existing.setEmail(email);
        existing.setPhoneNumber(dto.getPhoneNumber());
        existing.setDepartment(department);
        existing.setYearOfStudy(dto.getYearOfStudy());
        existing.setSemester(dto.getSemester());
        existing.setDateOfBirth(dto.getDateOfBirth());
        existing.setActive(dto.isActive());

        User user = existing.getUser();
        if (user != null) {
            user.setFullName(dto.getName().trim());
            user.setEmail(email);
            user.setActive(dto.isActive());
            if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
                user.setPassword(passwordEncoder.encode(dto.getPassword()));
            }
        }

        return studentRepository.save(existing);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = findById(id);
        studentRepository.delete(student);
    }

    @Transactional
    public void updateOwnProfile(String username, ProfileUpdateDto dto) {
        Student student = findByUsername(username);
        String newEmail = dto.getEmail() != null ? dto.getEmail().trim().toLowerCase() : "";
        if (newEmail.isEmpty()) {
            throw new IllegalArgumentException("Email address cannot be empty.");
        }
        if (!student.getEmail().equalsIgnoreCase(newEmail)
                && (studentRepository.existsByEmailIgnoreCase(newEmail) || userRepository.existsByEmailIgnoreCase(newEmail))) {
            throw new IllegalArgumentException("Email '" + newEmail + "' is already in use.");
        }
        if (dto.getName() != null && !dto.getName().trim().isEmpty()) {
            student.setName(dto.getName().trim());
            if (student.getUser() != null) {
                student.getUser().setFullName(dto.getName().trim());
            }
        }
        student.setEmail(newEmail);
        student.setPhoneNumber(dto.getPhoneNumber());
        student.setDateOfBirth(dto.getDateOfBirth());
        if (student.getUser() != null) {
            student.getUser().setEmail(newEmail);
        }
        studentRepository.save(student);
    }

    @Transactional
    public void changeOwnPassword(String username, PasswordChangeDto dto) {
        Student student = findByUsername(username);
        User user = student.getUser();
        if (user == null) {
            throw new IllegalStateException("User account not found.");
        }
        if (dto.getCurrentPassword() == null || !passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        if (dto.getNewPassword() == null || dto.getNewPassword().length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters long.");
        }
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirmation do not match.");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
    }
}
