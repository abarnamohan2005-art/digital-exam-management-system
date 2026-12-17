package com.college.exammanagement.config;

import com.college.exammanagement.dto.NotificationFormDto;
import com.college.exammanagement.entity.*;
import com.college.exammanagement.repository.*;
import com.college.exammanagement.service.NotificationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final ExaminationRepository examinationRepository;
    private final ExamRegistrationRepository registrationRepository;
    private final RegistrationSubjectRepository registrationSubjectRepository;
    private final ExamTimetableRepository timetableRepository;
    private final HallTicketRepository hallTicketRepository;
    private final NotificationService notificationService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           DepartmentRepository departmentRepository,
                           StudentRepository studentRepository,
                           SubjectRepository subjectRepository,
                           ExaminationRepository examinationRepository,
                           ExamRegistrationRepository registrationRepository,
                           RegistrationSubjectRepository registrationSubjectRepository,
                           ExamTimetableRepository timetableRepository,
                           HallTicketRepository hallTicketRepository,
                           NotificationService notificationService,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.examinationRepository = examinationRepository;
        this.registrationRepository = registrationRepository;
        this.registrationSubjectRepository = registrationSubjectRepository;
        this.timetableRepository = timetableRepository;
        this.hallTicketRepository = hallTicketRepository;
        this.notificationService = notificationService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // 1. Preserve existing admin account; create fixed default admin only if none exists
        ensureFixedAdminAccount();

        // 2. Link any existing students that do not yet have an associated User login account
        linkUnlinkedStudentsToUsers();

        // 3. Seed sample data ONLY when the database is completely empty (never overwrite or duplicate existing data)
        if (departmentRepository.count() > 0 || studentRepository.count() > 0) {
            return;
        }

        // Six Sample Departments
        Department it = departmentRepository.save(new Department("IT", "Information Technology", "Dr. S. Anitha", "Department of Information Technology"));
        Department cse = departmentRepository.save(new Department("CSE", "Computer Science Engineering", "Dr. V. Karthikeyan", "Department of Computer Science and Engineering"));
        Department ece = departmentRepository.save(new Department("ECE", "Electronics and Communication Engineering", "Dr. M. Lakshmi", "Department of Electronics and Communication Engineering"));
        Department eee = departmentRepository.save(new Department("EEE", "Electrical and Electronics Engineering", "Dr. R. Prakash", "Department of Electrical and Electronics Engineering"));
        Department mech = departmentRepository.save(new Department("MECH", "Mechanical Engineering", "Dr. K. Balasubramanian", "Department of Mechanical Engineering"));
        Department civil = departmentRepository.save(new Department("CIVIL", "Civil Engineering", "Dr. P. Meenakshi", "Department of Civil Engineering"));

        // 3. Twelve Realistic Student Accounts (including default username 'student')
        List<Student> students = new ArrayList<>();
        students.add(createStudent("student", "IT2024001", "Abarna Devi", "abarna.it@college.edu", "9876543210", it, 3, 5, LocalDate.of(2005, 5, 14)));
        students.add(createStudent("it2024002", "IT2024002", "Arjun Krishnan", "arjun.it@college.edu", "9876543211", it, 3, 5, LocalDate.of(2005, 8, 22)));
        students.add(createStudent("it2024003", "IT2024003", "Divya Bharathi", "divya.it@college.edu", "9876543212", it, 3, 5, LocalDate.of(2005, 2, 10)));
        students.add(createStudent("cse2024001", "CSE2024001", "Karthik Subramanian", "karthik.cse@college.edu", "9876543213", cse, 3, 5, LocalDate.of(2005, 11, 3)));
        students.add(createStudent("cse2024002", "CSE2024002", "Priya Dharshini", "priya.cse@college.edu", "9876543214", cse, 3, 5, LocalDate.of(2005, 4, 19)));
        students.add(createStudent("ece2024001", "ECE2024001", "Surya Narayanan", "surya.ece@college.edu", "9876543215", ece, 3, 5, LocalDate.of(2005, 7, 25)));
        students.add(createStudent("ece2024002", "ECE2024002", "Nivetha Shree", "nivetha.ece@college.edu", "9876543216", ece, 3, 5, LocalDate.of(2005, 9, 12)));
        students.add(createStudent("eee2024001", "EEE2024001", "Vigneshwaran M", "vignesh.eee@college.edu", "9876543217", eee, 3, 5, LocalDate.of(2005, 1, 28)));
        students.add(createStudent("mech2024001", "MECH2024001", "Harishankar R", "harish.mech@college.edu", "9876543218", mech, 3, 5, LocalDate.of(2005, 3, 17)));
        students.add(createStudent("civil2024001", "CIVIL2024001", "Keerthana V", "keerthana.civil@college.edu", "9876543219", civil, 3, 5, LocalDate.of(2005, 6, 8)));
        students.add(createStudent("it2025001", "IT2025001", "Sanjay Kumar", "sanjay.it@college.edu", "9876543220", it, 2, 3, LocalDate.of(2006, 10, 5)));
        students.add(createStudent("cse2025001", "CSE2025001", "Monisha S", "monisha.cse@college.edu", "9876543221", cse, 2, 3, LocalDate.of(2006, 12, 1)));

        // 4. Subjects for each Department (Semester 5 + Semester 3)
        List<Subject> itSem5 = List.of(
                subjectRepository.save(new Subject("IT3501", "Full Stack Web Development", it, 5, SubjectType.THEORY, 4)),
                subjectRepository.save(new Subject("IT3502", "Computer Networks & Security", it, 5, SubjectType.THEORY, 4)),
                subjectRepository.save(new Subject("IT3503", "Cloud Computing Architecture", it, 5, SubjectType.THEORY, 3)),
                subjectRepository.save(new Subject("IT3504", "Software Engineering & Testing", it, 5, SubjectType.THEORY, 3)),
                subjectRepository.save(new Subject("IT3511", "Web Frameworks Laboratory", it, 5, SubjectType.PRACTICAL, 2))
        );

        List<Subject> cseSem5 = List.of(
                subjectRepository.save(new Subject("CS3501", "Compiler Design", cse, 5, SubjectType.THEORY, 4)),
                subjectRepository.save(new Subject("CS3502", "Distributed Systems", cse, 5, SubjectType.THEORY, 3)),
                subjectRepository.save(new Subject("CS3503", "Machine Learning Foundations", cse, 5, SubjectType.THEORY, 4)),
                subjectRepository.save(new Subject("CS3511", "Machine Learning Laboratory", cse, 5, SubjectType.PRACTICAL, 2))
        );

        List<Subject> eceSem5 = List.of(
                subjectRepository.save(new Subject("EC3501", "Digital Signal Processing", ece, 5, SubjectType.THEORY, 4)),
                subjectRepository.save(new Subject("EC3502", "VLSI Design", ece, 5, SubjectType.THEORY, 3)),
                subjectRepository.save(new Subject("EC3503", "Microcontrollers & Embedded Systems", ece, 5, SubjectType.THEORY, 4)),
                subjectRepository.save(new Subject("EC3511", "VLSI & Embedded Lab", ece, 5, SubjectType.PRACTICAL, 2))
        );

        subjectRepository.save(new Subject("EE3501", "Power System Analysis", eee, 5, SubjectType.THEORY, 4));
        subjectRepository.save(new Subject("EE3502", "Control Systems Engineering", eee, 5, SubjectType.THEORY, 4));
        subjectRepository.save(new Subject("EE3511", "Power Electronics Lab", eee, 5, SubjectType.PRACTICAL, 2));

        subjectRepository.save(new Subject("ME3501", "Design of Machine Elements", mech, 5, SubjectType.THEORY, 4));
        subjectRepository.save(new Subject("ME3502", "Thermal Engineering II", mech, 5, SubjectType.THEORY, 4));
        subjectRepository.save(new Subject("ME3511", "CAD / CAM Laboratory", mech, 5, SubjectType.PRACTICAL, 2));

        subjectRepository.save(new Subject("CE3501", "Structural Analysis II", civil, 5, SubjectType.THEORY, 4));
        subjectRepository.save(new Subject("CE3502", "Geotechnical Engineering", civil, 5, SubjectType.THEORY, 3));
        subjectRepository.save(new Subject("CE3511", "Concrete & Highway Lab", civil, 5, SubjectType.PRACTICAL, 2));

        subjectRepository.save(new Subject("IT3301", "Data Structures and Algorithms", it, 3, SubjectType.THEORY, 4));
        subjectRepository.save(new Subject("IT3302", "Database Management Systems", it, 3, SubjectType.THEORY, 4));
        subjectRepository.save(new Subject("CS3301", "Object Oriented Programming", cse, 3, SubjectType.THEORY, 4));
        subjectRepository.save(new Subject("CS3302", "Computer Organization", cse, 3, SubjectType.THEORY, 3));

        // 5. Sample Examinations
        LocalDate today = LocalDate.now();
        Examination endSem5 = new Examination();
        endSem5.setExamName("End Semester Theory Examination - Nov/Dec 2026");
        endSem5.setAcademicYear("2026-2027");
        endSem5.setSemester(5);
        endSem5.setRegistrationStartDate(today.minusDays(5));
        endSem5.setRegistrationEndDate(today.plusDays(20));
        endSem5.setExamFee(new BigDecimal("1750.00"));
        endSem5.setPublished(true);
        endSem5.setDescription("Regular End Semester Examination for Semester V students across all departments.");
        endSem5 = examinationRepository.save(endSem5);

        Examination modelSem5 = new Examination();
        modelSem5.setExamName("Mid-Term & Practical Assessment - Oct 2026");
        modelSem5.setAcademicYear("2026-2027");
        modelSem5.setSemester(5);
        modelSem5.setRegistrationStartDate(today.minusDays(25));
        modelSem5.setRegistrationEndDate(today.plusDays(5));
        modelSem5.setExamFee(new BigDecimal("750.00"));
        modelSem5.setPublished(true);
        modelSem5.setDescription("Internal practical and model assessment for Semester V.");
        modelSem5 = examinationRepository.save(modelSem5);

        Examination endSem3 = new Examination();
        endSem3.setExamName("End Semester Examination - Sem III (2026-27)");
        endSem3.setAcademicYear("2026-2027");
        endSem3.setSemester(3);
        endSem3.setRegistrationStartDate(today.minusDays(3));
        endSem3.setRegistrationEndDate(today.plusDays(18));
        endSem3.setExamFee(new BigDecimal("1500.00"));
        endSem3.setPublished(true);
        endSem3.setDescription("Regular End Semester Examination for Semester III students.");
        examinationRepository.save(endSem3);

        // 6. Sample Timetable (Published for IT Sem 5 & CSE Sem 5; Draft for ECE Sem 5)
        createTimetableEntry(it, 5, itSem5.get(0), today.plusDays(25), LocalTime.of(10, 0), LocalTime.of(13, 0), "FN (Forenoon)", "Main Block - Hall A1", true);
        createTimetableEntry(it, 5, itSem5.get(1), today.plusDays(27), LocalTime.of(10, 0), LocalTime.of(13, 0), "FN (Forenoon)", "Main Block - Hall A1", true);
        createTimetableEntry(it, 5, itSem5.get(2), today.plusDays(29), LocalTime.of(10, 0), LocalTime.of(13, 0), "FN (Forenoon)", "Main Block - Hall A2", true);
        createTimetableEntry(it, 5, itSem5.get(3), today.plusDays(31), LocalTime.of(10, 0), LocalTime.of(13, 0), "FN (Forenoon)", "Main Block - Hall A2", true);
        createTimetableEntry(it, 5, itSem5.get(4), today.plusDays(33), LocalTime.of(14, 0), LocalTime.of(17, 0), "AN (Afternoon)", "IT Software Lab - 2", true);

        createTimetableEntry(cse, 5, cseSem5.get(0), today.plusDays(25), LocalTime.of(10, 0), LocalTime.of(13, 0), "FN (Forenoon)", "CS Block - Hall B1", true);
        createTimetableEntry(cse, 5, cseSem5.get(1), today.plusDays(27), LocalTime.of(10, 0), LocalTime.of(13, 0), "FN (Forenoon)", "CS Block - Hall B1", true);
        createTimetableEntry(cse, 5, cseSem5.get(2), today.plusDays(29), LocalTime.of(10, 0), LocalTime.of(13, 0), "FN (Forenoon)", "CS Block - Hall B2", true);
        createTimetableEntry(cse, 5, cseSem5.get(3), today.plusDays(32), LocalTime.of(14, 0), LocalTime.of(17, 0), "AN (Afternoon)", "AI & ML Lab", true);

        createTimetableEntry(ece, 5, eceSem5.get(0), today.plusDays(26), LocalTime.of(10, 0), LocalTime.of(13, 0), "FN (Forenoon)", "ECE Block - Hall C1", false);
        createTimetableEntry(ece, 5, eceSem5.get(1), today.plusDays(28), LocalTime.of(10, 0), LocalTime.of(13, 0), "FN (Forenoon)", "ECE Block - Hall C1", false);

        // 7. Sample Registrations & Hall Ticket
        Student demoStudent = students.get(0); // 'student' (IT2024001)
        ExamRegistration demoApprovedReg = new ExamRegistration();
        demoApprovedReg.setStudent(demoStudent);
        demoApprovedReg.setExamination(modelSem5);
        demoApprovedReg.setRegistrationDate(LocalDateTime.now().minusDays(4));
        demoApprovedReg.setStatus(RegistrationStatus.APPROVED);
        demoApprovedReg.setTotalFee(modelSem5.getExamFee());
        demoApprovedReg.setReviewedAt(LocalDateTime.now().minusDays(2));
        demoApprovedReg.setRemarks("Verified and approved by Controller of Examinations.");
        demoApprovedReg = registrationRepository.save(demoApprovedReg);
        for (Subject s : itSem5) {
            registrationSubjectRepository.save(new RegistrationSubject(demoApprovedReg, s));
        }

        HallTicket demoTicket = new HallTicket();
        demoTicket.setExamRegistration(demoApprovedReg);
        demoTicket.setStudent(demoStudent);
        demoTicket.setExamination(modelSem5);
        demoTicket.setHallTicketNumber(String.format("HT-IT-S5-%04d", demoApprovedReg.getId()));
        demoTicket.setExamCentre("Main Academic Block, Sri Vidya Engineering College");
        demoTicket.setPublished(true);
        demoTicket.setGeneratedAt(LocalDateTime.now().minusDays(2));
        demoTicket.setPublishedAt(LocalDateTime.now().minusDays(1));
        hallTicketRepository.save(demoTicket);

        // Pending registration for Arjun (IT2024002)
        Student arjun = students.get(1);
        ExamRegistration pendingReg1 = new ExamRegistration();
        pendingReg1.setStudent(arjun);
        pendingReg1.setExamination(endSem5);
        pendingReg1.setRegistrationDate(LocalDateTime.now().minusHours(12));
        pendingReg1.setStatus(RegistrationStatus.PENDING);
        pendingReg1.setTotalFee(endSem5.getExamFee());
        pendingReg1.setRemarks("Awaiting admin approval.");
        pendingReg1 = registrationRepository.save(pendingReg1);
        for (Subject s : itSem5) {
            registrationSubjectRepository.save(new RegistrationSubject(pendingReg1, s));
        }

        // Approved registration without hall ticket yet for Karthik (CSE2024001)
        Student karthik = students.get(3);
        ExamRegistration approvedReg2 = new ExamRegistration();
        approvedReg2.setStudent(karthik);
        approvedReg2.setExamination(endSem5);
        approvedReg2.setRegistrationDate(LocalDateTime.now().minusDays(1));
        approvedReg2.setStatus(RegistrationStatus.APPROVED);
        approvedReg2.setTotalFee(endSem5.getExamFee());
        approvedReg2.setReviewedAt(LocalDateTime.now().minusHours(6));
        approvedReg2.setRemarks("Approved.");
        approvedReg2 = registrationRepository.save(approvedReg2);
        for (Subject s : cseSem5) {
            registrationSubjectRepository.save(new RegistrationSubject(approvedReg2, s));
        }

        // Pending registration for Priya (CSE2024002)
        Student priya = students.get(4);
        ExamRegistration pendingReg2 = new ExamRegistration();
        pendingReg2.setStudent(priya);
        pendingReg2.setExamination(endSem5);
        pendingReg2.setRegistrationDate(LocalDateTime.now().minusHours(4));
        pendingReg2.setStatus(RegistrationStatus.PENDING);
        pendingReg2.setTotalFee(endSem5.getExamFee());
        pendingReg2.setRemarks("Submitted for verification.");
        pendingReg2 = registrationRepository.save(pendingReg2);
        for (Subject s : cseSem5) {
            registrationSubjectRepository.save(new RegistrationSubject(pendingReg2, s));
        }

        // 8. Sample Notifications
        NotificationFormDto n1 = new NotificationFormDto();
        n1.setTitle("End Semester Exam Registration Open (2026-2027)");
        n1.setMessage("Online examination registration for Nov/Dec 2026 End Semester Examinations is now open. Eligible students must select their subjects and submit before the closing date.");
        n1.setCategory(NotificationCategory.EXAM_REGISTRATION);
        n1.setTargetType(TargetType.ALL_STUDENTS);
        n1.setPublished(true);
        notificationService.createAndDeliver(n1);

        NotificationFormDto n2 = new NotificationFormDto();
        n2.setTitle("IT Semester 5 Examination Timetable Published");
        n2.setMessage("The official examination timetable for B.Tech Information Technology (Semester V) has been published. Kindly review the exam dates, sessions, and hall venues.");
        n2.setCategory(NotificationCategory.TIMETABLE);
        n2.setTargetType(TargetType.DEPARTMENT);
        n2.setTargetDepartmentId(it.getId());
        n2.setTargetSemester(5);
        n2.setPublished(true);
        notificationService.createAndDeliver(n2);

        NotificationFormDto n3 = new NotificationFormDto();
        n3.setTitle("Hall Ticket Published for Mid-Term & Practical Assessment");
        n3.setMessage("Your hall ticket (" + demoTicket.getHallTicketNumber() + ") has been published. Visit 'My Hall Ticket' to preview and download the PDF.");
        n3.setCategory(NotificationCategory.HALL_TICKET);
        n3.setTargetType(TargetType.INDIVIDUAL_STUDENT);
        n3.setTargetStudentId(demoStudent.getId());
        n3.setPublished(true);
        notificationService.createAndDeliver(n3);

        NotificationFormDto n4 = new NotificationFormDto();
        n4.setTitle("Examination Fee Payment Reminder");
        n4.setMessage("Students who have not yet completed their examination registration for Semester V are reminded to submit before the deadline to avoid late fees.");
        n4.setCategory(NotificationCategory.FEE_REMINDER);
        n4.setTargetType(TargetType.SEMESTER);
        n4.setTargetSemester(5);
        n4.setPublished(true);
        notificationService.createAndDeliver(n4);
    }

    public void ensureFixedAdminAccount() {
        if (!userRepository.existsByRole(Role.ADMIN) && userRepository.findByUsernameIgnoreCase("admin").isEmpty()) {
            User admin = new User(
                    "admin",
                    "admin@college.edu",
                    passwordEncoder.encode("admin123"),
                    "Dr. Rajesh Kumar (Controller of Examinations)",
                    Role.ADMIN
            );
            userRepository.save(admin);
        }
    }

    public void linkUnlinkedStudentsToUsers() {
        List<Student> unlinked = studentRepository.findUnlinkedStudents();
        for (Student student : unlinked) {
            User matchedUser = userRepository.findByUsernameIgnoreCase(student.getRegisterNumber())
                    .or(() -> userRepository.findByEmailIgnoreCase(student.getEmail()))
                    .orElse(null);

            if (matchedUser != null && matchedUser.getRole() == Role.STUDENT && matchedUser.getStudent() == null) {
                if (matchedUser.getPassword() == null || matchedUser.getPassword().isBlank()) {
                    matchedUser.setPassword(passwordEncoder.encode("student123"));
                    userRepository.save(matchedUser);
                }
                student.setUser(matchedUser);
                studentRepository.save(student);
                continue;
            }

            String baseUsername = student.getRegisterNumber() != null && !student.getRegisterNumber().isBlank()
                    ? student.getRegisterNumber().trim()
                    : "stu" + student.getId();
            String candidateUsername = baseUsername;
            int suffix = 1;
            while (userRepository.existsByUsernameIgnoreCase(candidateUsername)) {
                candidateUsername = baseUsername + "_" + suffix++;
            }

            String emailToSet = (student.getEmail() != null && !userRepository.existsByEmailIgnoreCase(student.getEmail()))
                    ? student.getEmail().trim().toLowerCase()
                    : null;

            User newUser = new User(
                    candidateUsername,
                    emailToSet,
                    passwordEncoder.encode("student123"),
                    student.getName(),
                    Role.STUDENT
            );
            newUser.setActive(student.isActive());
            User savedUser = userRepository.save(newUser);
            student.setUser(savedUser);
            studentRepository.save(student);
        }
    }

    private Student createStudent(String username, String regNo, String name, String email, String phone,
                                  Department dept, int year, int sem, LocalDate dob) {
        if (studentRepository.existsByRegisterNumberIgnoreCase(regNo)) {
            return studentRepository.findByRegisterNumberIgnoreCase(regNo).orElseThrow();
        }
        User user = new User(
                username,
                email,
                passwordEncoder.encode("student123"),
                name,
                Role.STUDENT
        );
        Student student = new Student();
        student.setRegisterNumber(regNo);
        student.setName(name);
        student.setEmail(email);
        student.setPhoneNumber(phone);
        student.setDepartment(dept);
        student.setYearOfStudy(year);
        student.setSemester(sem);
        student.setDateOfBirth(dob);
        student.setActive(true);
        student.setUser(user);
        return studentRepository.save(student);
    }

    private void createTimetableEntry(Department dept, int sem, Subject subject, LocalDate date,
                                      LocalTime start, LocalTime end, String session, String venue, boolean published) {
        ExamTimetable tt = new ExamTimetable();
        tt.setDepartment(dept);
        tt.setSemester(sem);
        tt.setSubject(subject);
        tt.setExamDate(date);
        tt.setDayOfWeek(date.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH));
        tt.setStartTime(start);
        tt.setEndTime(end);
        tt.setSessionName(session);
        tt.setVenue(venue);
        tt.setPublished(published);
        timetableRepository.save(tt);
    }
}
