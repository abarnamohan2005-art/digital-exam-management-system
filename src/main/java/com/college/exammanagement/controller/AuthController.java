package com.college.exammanagement.controller;

import com.college.exammanagement.dto.StudentSignupDto;
import com.college.exammanagement.service.DepartmentService;
import com.college.exammanagement.service.StudentService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final StudentService studentService;
    private final DepartmentService departmentService;

    public AuthController(StudentService studentService, DepartmentService departmentService) {
        this.studentService = studentService;
        this.departmentService = departmentService;
    }

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
                return "redirect:/admin/dashboard";
            }
            if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_STUDENT"))) {
                return "redirect:/student/dashboard";
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
                return "redirect:/admin/dashboard";
            }
            if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_STUDENT"))) {
                return "redirect:/student/dashboard";
            }
        }
        return "auth/login";
    }

    @GetMapping("/signup")
    public String signupPage(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            return "redirect:/";
        }
        model.addAttribute("signupDto", new StudentSignupDto());
        model.addAttribute("departments", departmentService.findAll());
        return "auth/signup";
    }

    @PostMapping("/signup")
    public String processSignup(@ModelAttribute("signupDto") StudentSignupDto signupDto,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        try {
            studentService.registerStudentFromSignup(signupDto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Account created successfully! Please sign in with your username or register number.");
            return "redirect:/login?registered=true";
        } catch (Exception e) {
            signupDto.setPassword(null);
            signupDto.setConfirmPassword(null);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("departments", departmentService.findAll());
            return "auth/signup";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "auth/access-denied";
    }
}
