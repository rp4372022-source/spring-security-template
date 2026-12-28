package com.rutik.auth.task;

import com.rutik.auth.user.User;
import com.rutik.auth.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskService {
    private final TaskRepo repo;
    private final UserService userService;

    @Transactional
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
        return toTaskResponse(getEntityById(id));
    }

    public Page<TaskResponse> getAll(Pageable pageable){
        return repo.findAll(pageable)
                .map(this::toTaskResponse);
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

    @Transactional
    public TaskResponse update(Long id, UpdateTaskRequest request) {
        Task task = getEntityById(id);

        task.setName(request.name());
        task.setDescription(request.description());

        return toTaskResponse(task);
    }

    @Transactional
    public void delete(Long id){
        Task task = getEntityById(id);

        repo.delete(task);
    }

    public Task getEntityById(Long id){
        return repo.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("No task found with id : "+id));
    }
}
