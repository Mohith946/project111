package com.example.demo.controller;

import com.example.demo.model.Event;
import com.example.demo.repository.IEventRepo;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


@Controller
@RequestMapping("/admin")
public class AdminViewController {

    @Autowired
    IEventRepo eventRepo;

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("role"));
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("events", eventRepo.findAll());
        return "admin/dashboard";
    }

    // show create event form
    @GetMapping("/events/new")
    public String newEventForm(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("event", new Event());
        return "admin/events-form";
    }

    @PostMapping("/events")
    public String saveEvent(@ModelAttribute Event event, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        eventRepo.save(event);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/events/edit/{id}")
    public String editEventForm(@PathVariable Integer id, HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        var ev = eventRepo.findById(id).orElse(null);
        model.addAttribute("event", ev);
        return "admin/events-form";
    }

    @PostMapping("/events/delete/{id}")
    public String deleteEvent(@PathVariable Integer id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        eventRepo.deleteById(id);
        return "redirect:/admin/dashboard";
    }
}

