package com.example.demo.controller;

import com.example.demo.model.Admin;
import com.example.demo.model.Student;
import com.example.demo.repository.IAdminRepo;
import com.example.demo.repository.IStudentRepo;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    @Autowired
    IAdminRepo adminRepo;

    @Autowired
    IStudentRepo studentRepo;

    // Show the login page
    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    // Handle login submission
    @PostMapping("/login")
    public String loginSubmit(@RequestParam String username,
                              @RequestParam String password,
                              @RequestParam String role,
                              HttpSession session,
                              Model model) {

        // 🔹 Check if the user is an Admin
        if ("admin".equalsIgnoreCase(role)) {
            var opt = adminRepo.findByUsername(username);
            if (opt.isPresent() && opt.get().getPassword().equals(password)) {

                // Store session attributes for logged-in admin
                session.setAttribute("role", "ADMIN");
                session.setAttribute("username", username);
                session.setAttribute("adminId", opt.get().getId());

                // ✅ Redirect admin to dashboard
                return "redirect:/admin/dashboard";

            } else {
                model.addAttribute("error", "Invalid admin credentials!");
                return "login";
            }
        }
        // 🔹 Otherwise, treat as a Student login
        else {
            var students = studentRepo.findAll();
            Student found = null;

            for (Student s : students) {
                // For demo: match by first name or ID
                if (s.getFirstName().equalsIgnoreCase(username)
                        || (s.getStudentId() != null && s.getStudentId().toString().equals(username))) {
                    found = s;
                    break;
                }
            }

            if (found != null) {
                // Store session attributes for logged-in student
                session.setAttribute("role", "STUDENT");
                session.setAttribute("studentId", found.getStudentId());
                session.setAttribute("username", found.getFirstName());

                // ✅ Redirect student to dashboard
                return "redirect:/student/dashboard";
            } else {
                model.addAttribute("error", "Invalid student username!");
                return "login";
            }
        }
    }

    // Logout and clear session
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
