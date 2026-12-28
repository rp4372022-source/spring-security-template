package com.rutik.auth.task;

public record UpdateTaskRequest(
        String name,
        String description
) {
}
