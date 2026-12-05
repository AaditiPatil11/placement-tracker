package com.placement.tracker.controller;

import com.placement.tracker.model.*;
import com.placement.tracker.repository.*;
import com.placement.tracker.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class DashboardController {
    private final UserService userService;
    private final UserRepository users;
    private final JobDriveRepository drives;
    private final JobApplicationRepository apps;

    public DashboardController(UserService userService, UserRepository users,
                               JobDriveRepository drives, JobApplicationRepository apps) {
        this.userService = userService;
        this.users = users;
        this.drives = drives;
        this.apps = apps;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        AppUser me = userService.current(auth);
        model.addAttribute("me", me);
        Map<String, Long> stats = new LinkedHashMap<>();

        if (me.getRole() == Role.ADMIN) {
            stats.put("Students", users.countByRole(Role.STUDENT));
            stats.put("Drives", drives.count());
            stats.put("Applications", apps.count());
            stats.put("Offers", apps.countByStatus(ApplicationStatus.OFFERED));
            Map<String, Long> breakdown = new LinkedHashMap<>();
            for (ApplicationStatus s : ApplicationStatus.values()) {
                breakdown.put(s.getLabel(), apps.countByStatus(s));
            }
            model.addAttribute("stats", stats);
            model.addAttribute("breakdown", breakdown);
            model.addAttribute("recent", apps.findTop10ByOrderByIdDesc());
            return "admin/dashboard";
        }

        stats.put("Total", apps.countByUser(me));
        for (ApplicationStatus s : new ApplicationStatus[]{ApplicationStatus.APPLIED, ApplicationStatus.SHORTLISTED,
                ApplicationStatus.INTERVIEW, ApplicationStatus.OFFERED, ApplicationStatus.REJECTED}) {
            stats.put(s.getLabel(), apps.countByUserAndStatus(me, s));
        }
        model.addAttribute("stats", stats);
        model.addAttribute("recent", apps.findByUserOrderByIdDesc(me).stream().limit(5).toList());
        model.addAttribute("openDrives", drives.findByActiveTrueOrderByDeadlineAsc().stream()
                .filter(d -> d.isOpen() && d.eligibleFor(me)).limit(4).toList());
        return "student/dashboard";
    }
}
