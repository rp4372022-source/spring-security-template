package com.rutik.auth.task;

public record AddTaskRequest (
        String name,
        String description,
        Status status,
        Long assignedTo
//        ,Long createdBy
){
}
