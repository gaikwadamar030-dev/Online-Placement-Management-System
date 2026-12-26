package com.placement.repository;

import com.placement.entity.*;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByCompanyId(Long companyId);
}
