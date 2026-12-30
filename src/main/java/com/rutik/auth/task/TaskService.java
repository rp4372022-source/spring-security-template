package com.rutik.auth.task;

import com.rutik.auth.user.User;
import com.rutik.auth.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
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

        User assignedTo = request.assignedTo() == null ? null : userService.getEntityById(request.assignedTo());
        User createdBy = userService.getEntityById(request.createdBy());

        Task task = Task.builder()
                .name(request.name())
                .description(request.description())
                .status(
                        assignedTo == null ?
                                Status.UNASSIGNED :
                                Status.PENDING
                )
                .assignedTo(assignedTo)
                .createdBy(createdBy)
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
                task.getAssignedTo() == null ? null : task.getAssignedTo().getId(),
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

    @Transactional
    public TaskResponse markAsCompleted(Long id){
        Task task = getEntityById(id);
        String currentUserEmail = getCurrentUserEmail();

        if(task.getAssignedTo() == null){
            throw new TaskException("Task not assigned yet");
        }
        if(!task.getAssignedTo().getEmail().equals(currentUserEmail)){
            throw new AccessDeniedException("You cannot complete someone else's task");
        }
        if(task.getStatus() != Status.IN_PROGRESS){
            throw new TaskException("no such task in progress with id "+id);
        }
        task.setStatus(Status.COMPLETED);
        return toTaskResponse(task);
    }

    @Transactional
    public TaskResponse assignTask(AssignTaskRequest request){
        User assignedUser = userService.getEntityById(request.assignedToId());
        Task task = getEntityById(request.taskId());

        // check if task has completed already
        if(task.getStatus() == Status.COMPLETED){
            throw new TaskException("Task already completed");
        }
        task.setStatus(Status.PENDING);
        task.setAssignedTo(assignedUser);
        return toTaskResponse(task);
    }

//    @Transactional
//    public TaskResponse updateStatus(Long id){
//        Task task = getEntityById(id);
//        if(task.getStatus() != Status.IN_PROGRESS){
//            throw new TaskException("no such task in progress with id "+id);
//        }
//        task.setStatus(Status.COMPLETED);
//
//        return toTaskResponse(task);
//    }
    private String getCurrentUserEmail(){
        return SecurityContextHolder.
                getContext()
                .getAuthentication()
                .getName();
    }
}
