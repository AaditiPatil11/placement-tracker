package com.placement.tracker.config;

import com.placement.tracker.model.JobDrive;
import com.placement.tracker.repository.JobDriveRepository;
import com.placement.tracker.repository.UserRepository;
import com.placement.tracker.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final UserService userService;
    private final JobDriveRepository drives;
    @Value("${app.admin.email}") private String adminEmail;
    @Value("${app.admin.password}") private String adminPassword;

    public DataSeeder(UserRepository users, UserService userService, JobDriveRepository drives) {
        this.users = users;
        this.userService = userService;
        this.drives = drives;
    }

    @Override
    public void run(String... args) {
        if (!users.existsByEmail(adminEmail.toLowerCase())) {
            userService.createAdmin("Placement Officer", adminEmail, adminPassword);
        }
        if (drives.count() == 0) {
            drives.save(drive("TechNova Solutions", "Software Engineer", "Bengaluru", 8.5, 7.0, "CSE,IT,ECE", 21,
                    "Full-stack role working on cloud products. Rounds: online test, 2 technical, HR."));
            drives.save(drive("DataBridge Analytics", "Data Analyst", "Hyderabad", 6.0, 6.5, "ALL", 30,
                    "SQL, Excel and basic Python. Rounds: aptitude, case study, interview."));
            drives.save(drive("BuildCore Infra", "Graduate Engineer Trainee", "Pune", 4.5, 6.0, "MECH,CIVIL,EEE", 14,
                    "Two-year training programme with site exposure."));
        }
    }

    private JobDrive drive(String company, String title, String loc, double lpa, double cgpa,
                           String branches, int daysAhead, String desc) {
        JobDrive d = new JobDrive();
        d.setCompany(company); d.setJobTitle(title); d.setLocation(loc);
        d.setPackageLpa(lpa); d.setMinCgpa(cgpa); d.setEligibleBranches(branches);
        d.setDeadline(LocalDate.now().plusDays(daysAhead)); d.setDescription(desc);
        return d;
    }
}
