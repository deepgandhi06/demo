package com.stas.user_service.feignClinets;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.stas.user_service.DTO.TaskDTO;

@FeignClient(name = "task-service", url = "${clients.task-service.url:}") // or use service name for discovery
public interface TaskClient {

    @GetMapping("/api/tasks/project/{projectId}")
    List<TaskDTO> getTasksByProject(@PathVariable("projectId") Long projectId);

    @GetMapping("/api/tasks/developer/{developerId}")
    List<TaskDTO> getTasksByDeveloper(@PathVariable("developerId") Long developerId);

    @GetMapping("/api/tasks/{id}")
    TaskDTO getTaskById(@PathVariable("id") Long id);

    @PostMapping("/api/tasks")
    TaskDTO createTask(@RequestBody TaskDTO task);

    @PutMapping("/api/tasks/{id}")
    TaskDTO updateTask(@PathVariable("id") Long id, @RequestBody TaskDTO task);

    @PostMapping("/api/tasks/{taskId}/assign/{developerId}")
    void assignDeveloper(@PathVariable("taskId") Long taskId, @PathVariable("developerId") Long developerId);

    @DeleteMapping("/api/tasks/{taskId}/assign/{developerId}")
    void removeDeveloper(@PathVariable("taskId") Long taskId, @PathVariable("developerId") Long developerId);

    @PatchMapping("/api/tasks/{taskId}/status")
    void updateTaskStatus(@PathVariable("taskId") Long taskId, @RequestParam("status") String status);

    @GetMapping("/api/tasks")
    List<TaskDTO> getAllTasks(); // optional: admin list
}

