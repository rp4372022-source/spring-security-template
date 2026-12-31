package com.rutik.auth.task;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService service;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    ResponseEntity<TaskResponse> add(@Valid @RequestBody AddTaskRequest request){
        TaskResponse response = service.createTask(request);

        URI loc = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(loc).body(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    @GetMapping("/{id}")
    ResponseEntity<TaskResponse> get(@PathVariable Long id){
        return ResponseEntity.ok(service.getTask(id));
    }

    @PreAuthorize("hasAnyRole('EMPLOYEE')")
    @GetMapping("/my")
    ResponseEntity<Page<TaskResponse>> getMyTasks(
            @PageableDefault(size = 10, direction = Sort.Direction.DESC) Pageable pageable
    ){
        return ResponseEntity.ok(service.getMyTasks(pageable));
    }

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @GetMapping
    ResponseEntity<Page<TaskResponse>> getAll(
            @PageableDefault(size = 10, direction = Sort.Direction.DESC) Pageable pageable
            ){
        return ResponseEntity.ok(service.getAll(pageable));
    }

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @PutMapping("/{id}")
    ResponseEntity<TaskResponse> update(@PathVariable Long id, @RequestBody UpdateTaskRequest request){
        return ResponseEntity.ok(service.update(id, request));
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id){
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @PatchMapping("completed/{id}")
    ResponseEntity<TaskResponse> markAsCompleted(@PathVariable Long id){
        return ResponseEntity.ok().body(service.markAsCompleted(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
    @PatchMapping("started/{id}")
    ResponseEntity<TaskResponse> markAsStarted(@PathVariable Long id){
        return ResponseEntity.ok().body(service.markAsStarted(id));
    }

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @PatchMapping("/assign")
    ResponseEntity<TaskResponse> assignTaskTo(@Valid @RequestBody AssignTaskRequest request){
        return ResponseEntity.ok().body(service.assignTask(request));
    }
}
