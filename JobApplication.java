package com.placement.tracker.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "applications")
@Getter @Setter @NoArgsConstructor
public class JobApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private AppUser user;
    /** null => externally found job tracked by the student */
    @ManyToOne
    private JobDrive drive;
    @NotBlank(message = "Company is required")
    private String company;
    @NotBlank(message = "Position is required")
    private String position;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.APPLIED;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate appliedOn = LocalDate.now();
    @Column(length = 1000)
    private String notes;

    public boolean isCampus() { return drive != null; }
}
