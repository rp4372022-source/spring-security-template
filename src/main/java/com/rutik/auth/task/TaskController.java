package com.rutik.auth.task;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService service;

    @PostMapping
    ResponseEntity<TaskResponse> add(@Valid @RequestBody AddTaskRequest request){
        TaskResponse response = service.createTask(request);

        URI loc = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(loc).body(response);
    }

    @GetMapping("/{id}")
    ResponseEntity<TaskResponse> get(@PathVariable Long id){
        return ResponseEntity.ok(service.getTask(id));
    }

    @GetMapping
    ResponseEntity<Page<TaskResponse>> getAll(
            @PageableDefault(size = 10, direction = Sort.Direction.DESC) Pageable pageable
            ){
        return ResponseEntity.ok(service.getAll(pageable));
    }

    @PutMapping("/{id}")
    ResponseEntity<TaskResponse> update(@PathVariable Long id, @RequestBody UpdateTaskRequest request){
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id){
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    ResponseEntity<TaskResponse> markAsCompleted(@PathVariable Long id){
        return ResponseEntity.ok().body(service.markAsCompleted(id));
    }
}
