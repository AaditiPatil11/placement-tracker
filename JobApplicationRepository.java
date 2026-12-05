package com.placement.tracker.repository;

import com.placement.tracker.model.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByUserOrderByIdDesc(AppUser user);
    List<JobApplication> findByDriveOrderByIdDesc(JobDrive drive);
    List<JobApplication> findTop10ByOrderByIdDesc();
    boolean existsByUserAndDrive(AppUser user, JobDrive drive);
    long countByUser(AppUser user);
    long countByUserAndStatus(AppUser user, ApplicationStatus status);
    long countByStatus(ApplicationStatus status);
    long countByDrive(JobDrive drive);
}
