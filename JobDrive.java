package com.placement.tracker.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "job_drives")
@Getter @Setter @NoArgsConstructor
public class JobDrive {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Company is required")
    private String company;
    @NotBlank(message = "Job title is required")
    private String jobTitle;
    private String location;
    private Double packageLpa;
    private Double minCgpa;
    /** Comma separated branches, or ALL */
    private String eligibleBranches = "ALL";
    @NotNull(message = "Deadline is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate deadline;
    @Column(length = 2000)
    private String description;
    private boolean active = true;

    public boolean isOpen() {
        return active && deadline != null && !deadline.isBefore(LocalDate.now());
    }

    public boolean eligibleFor(AppUser u) {
        if (minCgpa != null && (u.getCgpa() == null || u.getCgpa() < minCgpa)) return false;
        if (eligibleBranches == null || eligibleBranches.isBlank()
                || eligibleBranches.trim().equalsIgnoreCase("ALL")) return true;
        if (u.getBranch() == null) return false;
        for (String b : eligibleBranches.split(",")) {
            if (b.trim().equalsIgnoreCase(u.getBranch())) return true;
        }
        return false;
    }
}
