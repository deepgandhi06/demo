package com.stas.user_service.controller;



import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.stas.user_service.DTO.FeedbackDTO;
import com.stas.user_service.DTO.SkillDTO;
import com.stas.user_service.DTO.TaskDTO;
import com.stas.user_service.service.DeveloperService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/developer")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping("/dashboard/{developerId}")
    public ResponseEntity<Map<String, Object>> getDeveloperDashboardStats(@PathVariable Long developerId) {
        return ResponseEntity.ok(developerService.getDeveloperDashboardStats(developerId));
    }

    @GetMapping("/tasks/mine/{developerId}")
    public ResponseEntity<List<TaskDTO>> getMyTasks(@PathVariable Long developerId) {
        return ResponseEntity.ok(developerService.getMyTasks(developerId));
    }

    @GetMapping("/tasks")
    public ResponseEntity<List<TaskDTO>> getAllTasks() {
        return ResponseEntity.ok(developerService.getAllTasks());
    }

    @GetMapping("/tasks/{taskId}")
    public ResponseEntity<TaskDTO> getTaskById(@PathVariable Long taskId) {
        return ResponseEntity.ok(developerService.getTaskById(taskId));
    }

    @PutMapping("/tasks/{taskId}")
    public ResponseEntity<TaskDTO> updateTask(@PathVariable Long taskId, @RequestBody TaskDTO payload) {
        return ResponseEntity.ok(developerService.updateTask(taskId, payload));
    }

    @PostMapping("/tasks/{taskId}/assign/{developerId}")
    public ResponseEntity<Void> assignDev(@PathVariable Long taskId, @PathVariable Long developerId) {
        developerService.assignDeveloper(taskId, developerId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/tasks/{taskId}/assign/{developerId}")
    public ResponseEntity<Void> removeDev(@PathVariable Long taskId, @PathVariable Long developerId) {
        developerService.removeDeveloper(taskId, developerId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/tasks/{taskId}/status")
    public ResponseEntity<Void> updateTaskStatus(@PathVariable Long taskId, @RequestParam String status) {
        developerService.updateTaskStatus(taskId, status);
        return ResponseEntity.ok().build();
    }

    // skills
    @GetMapping("/{developerId}/skills")
    public ResponseEntity<List<SkillDTO>> getSkills(@PathVariable Long developerId) {
        return ResponseEntity.ok(developerService.getMySkills(developerId));
    }

    @PostMapping("/{developerId}/skills")
    public ResponseEntity<Void> addSkill(@PathVariable Long developerId, @RequestBody SkillDTO skill) {
        developerService.addSkill(developerId, skill);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{developerId}/skills/{skillId}")
    public ResponseEntity<Void> deleteSkill(@PathVariable Long developerId, @PathVariable Long skillId) {
        developerService.deleteSkill(developerId, skillId);
        return ResponseEntity.noContent().build();
    }

    // feedbacks
    @GetMapping("/{developerId}/feedbacks")
    public ResponseEntity<List<FeedbackDTO>> getFeedbacks(@PathVariable Long developerId) {
        return ResponseEntity.ok(developerService.getFeedbackForDeveloper(developerId));
    }

    @PostMapping("/{developerId}/feedbacks")
    public ResponseEntity<FeedbackDTO> createFeedback(@PathVariable Long developerId, @RequestBody FeedbackDTO dto) {
        dto.setRecipientId(developerId); // ensure recipient set
        return ResponseEntity.ok(developerService.createFeedback(dto));
    }
}

