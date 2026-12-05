package com.placement.tracker.repository;

import com.placement.tracker.model.JobDrive;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobDriveRepository extends JpaRepository<JobDrive, Long> {
    List<JobDrive> findByActiveTrueOrderByDeadlineAsc();
    List<JobDrive> findAllByOrderByDeadlineDesc();
}
