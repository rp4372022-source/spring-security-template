package com.rutik.auth.task;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface TaskRepo extends JpaRepository<Task,Long> {

    Page<Task> findByAssignedTo_Email(String email, Pageable pageable);
}
