package com.rutik.auth.task;

import com.rutik.auth.security.CustomUserDetails;
import com.rutik.auth.user.Role;
import com.rutik.auth.user.User;
import com.rutik.auth.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskService {
    private final TaskRepo repo;
    private final UserService userService;

    @Transactional
    public TaskResponse createTask(AddTaskRequest request){

        User createdBy = ((CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getUser();
        User assignedTo = request.assignedTo() == null ? null : userService.getEntityById(request.assignedTo());

        Task task = Task.builder()
                .name(request.name())
                .description(request.description())
                .status(assignedTo == null ? Status.UNASSIGNED : Status.PENDING)
                .assignedTo(assignedTo)
                .createdBy(createdBy)
                .build();

        task = repo.save(task);

        return toTaskResponse(task);
    }

    public TaskResponse getTask(Long id){
        boolean isAdminOrManager = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getAuthorities()
                .stream().anyMatch(a ->
                        a.getAuthority().equals("ROLE_ADMIN")
                                || a.getAuthority().equals("ROLE_MANAGER")
                );

        String currentEmployeeEmail = getCurrentUserEmail();

        Task task = getEntityById(id);

        if(!isAdminOrManager) {
            if (task.getAssignedTo() == null || !task.getAssignedTo().getEmail().equals(currentEmployeeEmail)) {
                throw new AccessDeniedException("You cannot access someone else task");
            }
        }

        return toTaskResponse(task);
    }

    public Page<TaskResponse> getAll(Pageable pageable){
        return repo.findAll(pageable)
                .map(this::toTaskResponse);
    }

    public Page<TaskResponse> getMyTasks(Pageable pageable){
        String currentUserEmail = getCurrentUserEmail();
        return repo.findByAssignedTo_Email(currentUserEmail, pageable)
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
        Task task = getAuthorizedTask(id);

        if(!hasRole("ROLE_ADMIN") && task.getStatus() != Status.IN_PROGRESS){
            throw new TaskException("Task currently not in progress");
        }
        task.setStatus(Status.COMPLETED);
        return toTaskResponse(task);
    }

    @Transactional
    public TaskResponse markAsStarted(Long id) {
        Task task = getAuthorizedTask(id);

        if(task.getStatus() != Status.PENDING){
            throw new TaskException("Task not pending anymore");
        }

        task.setStatus(Status.IN_PROGRESS);
        return toTaskResponse(task);
    }

    @Transactional
    public TaskResponse assignTask(AssignTaskRequest request){
        User assignedUser = userService.getEntityById(request.assignedToId());

        if(assignedUser.getRole() != Role.EMPLOYEE){
            throw new IllegalAssignException("role of give user is not employee");
        }

        Task task = getEntityById(request.taskId());
        if(task.getAssignedTo() != null && task.getAssignedTo().getId().equals(assignedUser.getId())){
            throw new TaskException("Task is already assigned to this user");
        }
        if(task.getStatus() == Status.IN_PROGRESS){
            throw new TaskException("Task already in progress");
        }
        if(task.getStatus() == Status.COMPLETED){
            throw new TaskException("Task already completed");
        }
        task.setStatus(Status.PENDING);
        task.setAssignedTo(assignedUser);
        return toTaskResponse(task);
    }

    private String getCurrentUserEmail(){
        return SecurityContextHolder.
                getContext()
                .getAuthentication()
                .getName();
    }

    private Task getAuthorizedTask(Long id){
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication().getAuthorities()
                .stream().anyMatch(a-> a.getAuthority().equals("ROLE_ADMIN"));

        String currentUserEmail = getCurrentUserEmail();
        Task task = getEntityById(id);

        if(!isAdmin && (task.getAssignedTo()== null || !currentUserEmail.equals(task.getAssignedTo().getEmail()))){
            throw new AccessDeniedException("You are not authorized to modify this task");
        }

        return task;
    }

    private boolean hasRole(String ...roles){
        return SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(
                        a-> Set.of(roles).contains(a.getAuthority())
                );
    }
}
