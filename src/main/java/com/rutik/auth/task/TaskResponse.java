package com.rutik.auth.task;

import java.sql.Timestamp;

public record TaskResponse(
        Long id,
        String name,
        String description,
        Status status,
        Long assignedTo,
        Long createdBy,
        Timestamp createdAt
) {
}
