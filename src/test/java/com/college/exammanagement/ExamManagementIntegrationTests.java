package com.college.exammanagement;

import com.college.exammanagement.config.DataInitializer;
import com.college.exammanagement.entity.*;
import com.college.exammanagement.repository.*;
import com.college.exammanagement.service.HallTicketService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ExamManagementIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private ExaminationRepository examinationRepository;

    @Autowired
    private ExamRegistrationRepository registrationRepository;

    @Autowired
    private HallTicketRepository hallTicketRepository;

    @Autowired
    private StudentNotificationRepository studentNotificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DataInitializer dataInitializer;

    @Autowired
    private HallTicketService hallTicketService;

    private MockHttpSession loginAs(String username, String password, String expectedRedirect) throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", username)
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl(expectedRedirect))
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test
    void testRoleBasedLoginsAndRestrictions() throws Exception {
        MockHttpSession adminSession = loginAs("admin", "admin123", "/admin/dashboard");
        mockMvc.perform(get("/admin/dashboard").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"));

        mockMvc.perform(get("/student/dashboard").session(adminSession))
                .andExpect(status().isForbidden());

        MockHttpSession studentSession = loginAs("student", "student123", "/student/dashboard");
        mockMvc.perform(get("/student/dashboard").session(studentSession))
                .andExpect(status().isOk())
                .andExpect(view().name("student/dashboard"));

        mockMvc.perform(get("/admin/dashboard").session(studentSession))
                .andExpect(status().isForbidden());

        // Student login using register number
        MockHttpSession regNoSession = loginAs("IT2024001", "student123", "/student/dashboard");
        mockMvc.perform(get("/student/profile").session(regNoSession))
                .andExpect(status().isOk());
    }

    @Test
    void testAdminCrudOperations() throws Exception {
        MockHttpSession adminSession = loginAs("admin", "admin123", "/admin/dashboard");

        // Create Department
        mockMvc.perform(post("/admin/departments/save").session(adminSession).with(csrf())
                        .param("code", "AI")
                        .param("name", "Artificial Intelligence")
                        .param("hodName", "Dr. K. Anand"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/departments"));

        Department aiDept = departmentRepository.findByCodeIgnoreCase("AI").orElseThrow();
        assertThat(aiDept.getName()).isEqualTo("Artificial Intelligence");

        // Create Subject in AI Dept
        mockMvc.perform(post("/admin/subjects/save").session(adminSession).with(csrf())
                        .param("subjectCode", "AI3501")
                        .param("subjectName", "Deep Learning")
                        .param("departmentId", String.valueOf(aiDept.getId()))
                        .param("semester", "5")
                        .param("subjectType", "THEORY")
                        .param("credits", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/subjects"));

        assertThat(subjectRepository.existsBySubjectCodeIgnoreCase("AI3501")).isTrue();

        // Create Student in AI Dept
        mockMvc.perform(post("/admin/students/save").session(adminSession).with(csrf())
                        .param("registerNumber", "AI2024001")
                        .param("name", "Test AI Student")
                        .param("email", "test.ai@college.edu")
                        .param("phoneNumber", "9999999999")
                        .param("departmentId", String.valueOf(aiDept.getId()))
                        .param("yearOfStudy", "3")
                        .param("semester", "5")
                        .param("dateOfBirth", "2005-01-15")
                        .param("password", "pass123")
                        .param("active", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/students"));

        assertThat(studentRepository.existsByRegisterNumberIgnoreCase("AI2024001")).isTrue();
    }

    @Test
    void testEndToEndRegistrationApprovalHallTicketAndTimetablePdf() throws Exception {
        MockHttpSession studentSession = loginAs("student", "student123", "/student/dashboard");
        Student demoStudent = studentRepository.findByRegisterNumberIgnoreCase("IT2024001").orElseThrow();
        Department itDept = demoStudent.getDepartment();
        List<Subject> itSem5Subjects = subjectRepository.findByDepartmentIdAndSemester(itDept.getId(), 5);
        Examination endSemExam = examinationRepository.findByPublishedTrueAndSemesterOrderByRegistrationStartDateDesc(5)
                .stream()
                .filter(e -> e.getExamName().contains("End Semester Theory"))
                .findFirst()
                .orElseThrow();

        // 1. Submit student registration
        mockMvc.perform(post("/student/exam-registration/submit").session(studentSession).with(csrf())
                        .param("examinationId", String.valueOf(endSemExam.getId()))
                        .param("subjectIds", String.valueOf(itSem5Subjects.get(0).getId()),
                                String.valueOf(itSem5Subjects.get(1).getId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/registrations"));

        assertThat(registrationRepository.existsByStudentIdAndExaminationId(demoStudent.getId(), endSemExam.getId())).isTrue();

        // 2. Duplicate registration prevented
        mockMvc.perform(post("/student/exam-registration/submit").session(studentSession).with(csrf())
                        .param("examinationId", String.valueOf(endSemExam.getId()))
                        .param("subjectIds", String.valueOf(itSem5Subjects.get(0).getId())))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("errorMessage"));

        // 3. Admin approves registration, generates & publishes hall ticket
        MockHttpSession adminSession = loginAs("admin", "admin123", "/admin/dashboard");
        ExamRegistration reg = registrationRepository.findByStudentIdWithDetails(demoStudent.getId())
                .stream()
                .filter(r -> r.getExamination().getId().equals(endSemExam.getId()))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(post("/admin/registrations/approve/" + reg.getId()).session(adminSession).with(csrf())
                        .param("remarks", "Verified OK"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(post("/admin/hall-tickets/generate/" + reg.getId()).session(adminSession).with(csrf()))
                .andExpect(status().is3xxRedirection());

        HallTicket generated = hallTicketRepository.findByExamRegistrationId(reg.getId()).orElseThrow();
        mockMvc.perform(post("/admin/hall-tickets/publish/" + generated.getId()).session(adminSession).with(csrf()))
                .andExpect(status().is3xxRedirection());

        // 4. Student previews and downloads Hall Ticket PDF
        mockMvc.perform(get("/student/hall-tickets/preview/" + generated.getId()).session(studentSession))
                .andExpect(status().isOk())
                .andExpect(view().name("student/hall-ticket-preview"));

        MvcResult htPdf = mockMvc.perform(get("/student/hall-tickets/download/" + generated.getId()).session(studentSession))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn();
        byte[] pdfBytes = htPdf.getResponse().getContentAsByteArray();
        assertThat(new String(pdfBytes, 0, 4)).isEqualTo("%PDF");

        // 5. Student downloads Timetable PDF
        MvcResult ttPdf = mockMvc.perform(get("/student/timetable/download").session(studentSession))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn();
        assertThat(new String(ttPdf.getResponse().getContentAsByteArray(), 0, 4)).isEqualTo("%PDF");

        // 6. Admin publishes ECE Sem 5 timetable and notifies ECE students
        Department ece = departmentRepository.findByCodeIgnoreCase("ECE").orElseThrow();
        mockMvc.perform(post("/admin/timetables/publish").session(adminSession).with(csrf())
                        .param("departmentId", String.valueOf(ece.getId()))
                        .param("semester", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("successMessage"));

        Student eceStudent = studentRepository.findByRegisterNumberIgnoreCase("ECE2024001").orElseThrow();
        long eceUnread = studentNotificationRepository.countUnreadByStudentId(eceStudent.getId());
        assertThat(eceUnread).isGreaterThan(0);

        // 7. Student reads notification -> marks as read
        List<StudentNotification> studentNotifs = studentNotificationRepository.findByStudentIdWithNotification(demoStudent.getId());
        assertThat(studentNotifs).isNotEmpty();
        StudentNotification firstUnread = studentNotifs.stream().filter(sn -> !sn.isRead()).findFirst().orElseThrow();
        mockMvc.perform(get("/student/notifications/" + firstUnread.getId()).session(studentSession))
                .andExpect(status().is3xxRedirection());
        StudentNotification reloaded = studentNotificationRepository.findById(firstUnread.getId()).orElseThrow();
        assertThat(reloaded.isRead()).isTrue();
    }

    @Test
    void testPreservationLinkingAndNewStudentSignup() throws Exception {
        long initialStudents = studentRepository.count();
        long initialUsers = userRepository.count();
        long initialRegs = registrationRepository.count();

        // Re-running DataInitializer must NOT duplicate admin, students, or registrations
        dataInitializer.run();
        assertThat(studentRepository.count()).isEqualTo(initialStudents);
        assertThat(userRepository.count()).isEqualTo(initialUsers);
        assertThat(registrationRepository.count()).isEqualTo(initialRegs);

        // Legacy unlinked student gets linked without changing student ID or details
        Department itDept = departmentRepository.findByCodeIgnoreCase("IT").orElseThrow();
        Student legacy = new Student();
        legacy.setRegisterNumber("IT2023999");
        legacy.setName("Legacy Student");
        legacy.setEmail("legacy.it@college.edu");
        legacy.setPhoneNumber("9876500000");
        legacy.setDepartment(itDept);
        legacy.setYearOfStudy(4);
        legacy.setSemester(7);
        legacy.setDateOfBirth(LocalDate.of(2004, 8, 15));
        legacy.setActive(true);
        legacy = studentRepository.save(legacy);
        Long legacyId = legacy.getId();

        dataInitializer.linkUnlinkedStudentsToUsers();

        Student linkedLegacy = studentRepository.findByIdWithDetails(legacyId).orElseThrow();
        assertThat(linkedLegacy.getId()).isEqualTo(legacyId);
        assertThat(linkedLegacy.getName()).isEqualTo("Legacy Student");
        assertThat(linkedLegacy.getUser()).isNotNull();
        assertThat(linkedLegacy.getUser().getRole()).isEqualTo(Role.STUDENT);

        MockHttpSession legacySession = loginAs("IT2023999", "student123", "/student/dashboard");
        mockMvc.perform(get("/student/dashboard").session(legacySession))
                .andExpect(status().isOk());

        // New student signup via /signup (trying to pass role=ADMIN must be ignored -> always STUDENT)
        mockMvc.perform(get("/signup"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/signup"));

        mockMvc.perform(post("/signup").with(csrf())
                        .param("registerNumber", "IT2024999")
                        .param("name", "Newly Signed Up Student")
                        .param("email", "newstudent.it@college.edu")
                        .param("phoneNumber", "9123456789")
                        .param("departmentId", String.valueOf(itDept.getId()))
                        .param("yearOfStudy", "3")
                        .param("semester", "5")
                        .param("username", "newstudent999")
                        .param("password", "MySecret123")
                        .param("confirmPassword", "MySecret123")
                        .param("role", "ADMIN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registered=true"));

        Student signedUp = studentRepository.findByRegisterNumberWithDetails("IT2024999").orElseThrow();
        assertThat(signedUp.getUser()).isNotNull();
        assertThat(signedUp.getUser().getRole()).isEqualTo(Role.STUDENT);

        MockHttpSession newStudentSession = loginAs("newstudent999", "MySecret123", "/student/dashboard");
        mockMvc.perform(get("/student/dashboard").session(newStudentSession))
                .andExpect(status().isOk());
        mockMvc.perform(get("/admin/dashboard").session(newStudentSession))
                .andExpect(status().isForbidden());

        // Duplicate register number and duplicate email rejected on /signup
        mockMvc.perform(post("/signup").with(csrf())
                        .param("registerNumber", "IT2024999")
                        .param("name", "Duplicate Reg")
                        .param("email", "other.unique@college.edu")
                        .param("departmentId", String.valueOf(itDept.getId()))
                        .param("yearOfStudy", "3")
                        .param("semester", "5")
                        .param("password", "MySecret123")
                        .param("confirmPassword", "MySecret123"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("errorMessage"));

        mockMvc.perform(post("/signup").with(csrf())
                        .param("registerNumber", "IT2024998")
                        .param("name", "Duplicate Email")
                        .param("email", "newstudent.it@college.edu")
                        .param("departmentId", String.valueOf(itDept.getId()))
                        .param("yearOfStudy", "3")
                        .param("semester", "5")
                        .param("password", "MySecret123")
                        .param("confirmPassword", "MySecret123"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("errorMessage"));
    }
}
