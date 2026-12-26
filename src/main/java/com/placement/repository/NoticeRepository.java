package com.placement.repository;

import com.placement.entity.*;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface NoticeRepository extends JpaRepository<Notice, Long> {
    List<Notice> findByUserIdOrderByCreatedAtDesc(Long userId);
}
