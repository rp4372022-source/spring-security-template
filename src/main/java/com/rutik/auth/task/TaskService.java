package com.rutik.auth.task;

import com.rutik.auth.user.User;
import com.rutik.auth.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepo repo;
    private final UserService userService;

    public TaskResponse createTask(AddTaskRequest request){

        User assignedTo = userService.getEntityById(request.assignedTo());
        User assignedBy = userService.getEntityById(request.createdBy());

        Task task = Task.builder()
                .name(request.name())
                .description(request.description())
                .assignedTo(assignedTo)
                .createdBy(assignedBy)
                .build();

        task = repo.save(task);

        return toTaskResponse(task);
    }

    public TaskResponse getTask(Long id){
        Task task = repo.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("No task found with id : "+id));
        return toTaskResponse(task);
    }

    public Page<Task> getAll(Pageable pageable){
        return repo.findAll(pageable);
    }

    private TaskResponse toTaskResponse(Task task){
        return new TaskResponse(
                task.getId(),
                task.getName(),
                task.getDescription(),
                task.getStatus(),
                task.getAssignedTo().getId(),
                task.getCreatedBy().getId(),
                task.getCreatedAt()
        );
    }

}
