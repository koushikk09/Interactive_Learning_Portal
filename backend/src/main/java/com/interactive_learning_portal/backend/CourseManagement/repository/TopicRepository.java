package com.example.coursemanagement.repository;

import com.example.coursemanagement.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicRepository extends JpaRepository<Topic, Long> {
}