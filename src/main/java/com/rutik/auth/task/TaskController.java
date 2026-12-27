package com.rutik.auth.task;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.awt.print.Pageable;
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

    @GetMapping("/{id}")
    ResponseEntity<TaskResponse> getAll(
            @PageableDefault(size = 10, sort = ) Pageable pageable
            ){
        return ResponseEntity.ok(service.getAll(pageable));
    }
}
