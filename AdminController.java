package com.placement.tracker.controller;

import com.placement.tracker.model.*;
import com.placement.tracker.repository.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final JobDriveRepository drives;
    private final JobApplicationRepository apps;
    private final UserRepository users;

    public AdminController(JobDriveRepository drives, JobApplicationRepository apps, UserRepository users) {
        this.drives = drives;
        this.apps = apps;
        this.users = users;
    }

    @GetMapping("/drives")
    public String list(Model model) {
        List<JobDrive> all = drives.findAllByOrderByDeadlineDesc();
        Map<Long, Long> counts = new HashMap<>();
        all.forEach(d -> counts.put(d.getId(), apps.countByDrive(d)));
        model.addAttribute("drives", all);
        model.addAttribute("counts", counts);
        return "admin/drives";
    }

    @GetMapping("/drives/new")
    public String newDrive(Model model) {
        model.addAttribute("drive", new JobDrive());
        model.addAttribute("editing", false);
        return "admin/drive-form";
    }

    @PostMapping("/drives")
    public String create(@Valid @ModelAttribute("drive") JobDrive drive, BindingResult result,
                         Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("editing", false);
            return "admin/drive-form";
        }
        drive.setId(null);
        drives.save(drive);
        ra.addFlashAttribute("msg", "Drive posted for " + drive.getCompany() + ".");
        return "redirect:/admin/drives";
    }

    @GetMapping("/drives/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("drive", drives.findById(id).orElseThrow());
        model.addAttribute("editing", true);
        return "admin/drive-form";
    }

    @PostMapping("/drives/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("drive") JobDrive drive,
                         BindingResult result, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            drive.setId(id);
            model.addAttribute("editing", true);
            return "admin/drive-form";
        }
        drive.setId(id);
        drives.save(drive);
        ra.addFlashAttribute("msg", "Drive updated.");
        return "redirect:/admin/drives";
    }

    @PostMapping("/drives/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes ra) {
        JobDrive d = drives.findById(id).orElseThrow();
        d.setActive(!d.isActive());
        drives.save(d);
        ra.addFlashAttribute("msg", d.getCompany() + (d.isActive() ? " reopened." : " closed."));
        return "redirect:/admin/drives";
    }

    @GetMapping("/drives/{id}/applicants")
    public String applicants(@PathVariable Long id, Model model) {
        JobDrive d = drives.findById(id).orElseThrow();
        model.addAttribute("drive", d);
        model.addAttribute("applications", apps.findByDriveOrderByIdDesc(d));
        model.addAttribute("statuses", ApplicationStatus.values());
        return "admin/applicants";
    }

    @PostMapping("/applications/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam ApplicationStatus status, RedirectAttributes ra) {
        JobApplication a = apps.findById(id).orElseThrow();
        a.setStatus(status);
        apps.save(a);
        ra.addFlashAttribute("msg", a.getUser().getFullName() + " marked " + status.getLabel() + ".");
        return "redirect:/admin/drives/" + a.getDrive().getId() + "/applicants";
    }

    @GetMapping("/students")
    public String students(Model model) {
        List<AppUser> list = users.findByRoleOrderByFullNameAsc(Role.STUDENT);
        Map<Long, Long> counts = new HashMap<>();
        list.forEach(u -> counts.put(u.getId(), apps.countByUser(u)));
        model.addAttribute("students", list);
        model.addAttribute("counts", counts);
        return "admin/students";
    }
}
