package com.interactive_learning_portal.backend.coursemanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.interactive_learning_portal.backend.coursemanagement.entity.Subject;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {
<<<<<<< HEAD

    Optional<Subject> findByNameIgnoreCase(String name);
=======
>>>>>>> 716389d62b870bf594f56a99ebc207d13065f5a4

    @Query("SELECT DISTINCT s.name FROM Subject s")
    List<String> findDistinctSubjectNames();
}
