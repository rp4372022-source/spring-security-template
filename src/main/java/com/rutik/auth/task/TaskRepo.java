package com.rutik.auth.task;

import org.springframework.data.jpa.repository.JpaRepository;

interface TaskRepo extends JpaRepository<Task,Long> {

}
