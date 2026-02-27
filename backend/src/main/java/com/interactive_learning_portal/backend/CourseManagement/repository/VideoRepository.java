package com.example.coursemanagement.repository;

import com.example.coursemanagement.entity.Videos;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoRepository extends JpaRepository<Videos, Long> {
}