package com.placement.tracker.controller;

import com.placement.tracker.model.*;
import com.placement.tracker.repository.*;
import com.placement.tracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class StudentController {
    private final UserService userService;
    private final JobDriveRepository drives;
    private final JobApplicationRepository apps;

    public StudentController(UserService userService, JobDriveRepository drives, JobApplicationRepository apps) {
        this.userService = userService;
        this.drives = drives;
        this.apps = apps;
    }

    // ---------- campus drives ----------
    @GetMapping("/drives")
    public String listDrives(Authentication auth, Model model) {
        AppUser me = userService.current(auth);
        Set<Long> applied = apps.findByUserOrderByIdDesc(me).stream()
                .filter(a -> a.getDrive() != null).map(a -> a.getDrive().getId()).collect(Collectors.toSet());
        model.addAttribute("me", me);
        model.addAttribute("drives", drives.findByActiveTrueOrderByDeadlineAsc());
        model.addAttribute("appliedIds", applied);
        return "student/drives";
    }

    @PostMapping("/drives/{id}/apply")
    public String apply(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        AppUser me = userService.current(auth);
        JobDrive d = drives.findById(id).orElse(null);
        if (d == null || !d.isOpen()) {
            ra.addFlashAttribute("error", "This drive is closed.");
        } else if (!d.eligibleFor(me)) {
            ra.addFlashAttribute("error", "You do not meet the eligibility criteria for " + d.getCompany() + ".");
        } else if (apps.existsByUserAndDrive(me, d)) {
            ra.addFlashAttribute("error", "You already applied to this drive.");
        } else {
            JobApplication a = new JobApplication();
            a.setUser(me); a.setDrive(d);
            a.setCompany(d.getCompany()); a.setPosition(d.getJobTitle());
            a.setStatus(ApplicationStatus.APPLIED); a.setAppliedOn(LocalDate.now());
            apps.save(a);
            ra.addFlashAttribute("msg", "Applied to " + d.getCompany() + " successfully!");
        }
        return "redirect:/drives";
    }

    // ---------- my applications ----------
    @GetMapping("/applications")
    public String myApplications(Authentication auth, Model model) {
        AppUser me = userService.current(auth);
        model.addAttribute("me", me);
        model.addAttribute("applications", apps.findByUserOrderByIdDesc(me));
        return "student/applications";
    }

    @GetMapping("/applications/new")
    public String newApplication(Model model) {
        model.addAttribute("jobApp", new JobApplication());
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("editing", false);
        return "student/application-form";
    }

    @PostMapping("/applications")
    public String createApplication(@Valid @ModelAttribute("jobApp") JobApplication form, BindingResult result,
                                    Authentication auth, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("statuses", ApplicationStatus.values());
            model.addAttribute("editing", false);
            return "student/application-form";
        }
        form.setId(null);
        form.setDrive(null);
        form.setUser(userService.current(auth));
        apps.save(form);
        ra.addFlashAttribute("msg", "Application added.");
        return "redirect:/applications";
    }

    @GetMapping("/applications/{id}/edit")
    public String editApplication(@PathVariable Long id, Authentication auth, Model model) {
        JobApplication a = owned(id, auth);
        model.addAttribute("jobApp", a);
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("editing", true);
        return "student/application-form";
    }

    @PostMapping("/applications/{id}")
    public String updateApplication(@PathVariable Long id, @Valid @ModelAttribute("jobApp") JobApplication form,
                                    BindingResult result, Authentication auth, Model model, RedirectAttributes ra) {
        JobApplication a = owned(id, auth);
        if (result.hasErrors() && !a.isCampus()) {
            form.setId(id);
            model.addAttribute("statuses", ApplicationStatus.values());
            model.addAttribute("editing", true);
            return "student/application-form";
        }
        a.setNotes(form.getNotes());
        if (!a.isCampus()) {   // campus status is controlled by the placement cell
            a.setCompany(form.getCompany());
            a.setPosition(form.getPosition());
            a.setStatus(form.getStatus());
            a.setAppliedOn(form.getAppliedOn());
        }
        apps.save(a);
        ra.addFlashAttribute("msg", "Application updated.");
        return "redirect:/applications";
    }

    @PostMapping("/applications/{id}/delete")
    public String delete(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        apps.delete(owned(id, auth));
        ra.addFlashAttribute("msg", "Application removed.");
        return "redirect:/applications";
    }

    private JobApplication owned(Long id, Authentication auth) {
        JobApplication a = apps.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
        if (!a.getUser().getEmail().equals(auth.getName())) {
            throw new org.springframework.security.access.AccessDeniedException("Not your application");
        }
        return a;
    }
}
