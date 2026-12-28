package com.rutik.auth.task;

public record AssignTaskRequest(
        Long assignedToId,
        Long taskId
) {
}
