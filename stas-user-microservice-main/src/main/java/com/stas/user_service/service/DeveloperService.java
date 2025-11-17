package com.stas.user_service.service;





import com.stas.user_service.entity.User;
import com.stas.user_service.entity.Skill;
import com.stas.user_service.entity.UserSkill;
import com.stas.user_service.feignClinets.FeedbackClient;
import com.stas.user_service.feignClinets.TaskClient;
import com.stas.user_service.repository.UserRepository;
import com.stas.user_service.repository.SkillRepository;
import com.stas.user_service.repository.UserSkillRepository;
import com.stas.user_service.DTO.FeedbackDTO;
import com.stas.user_service.DTO.SkillDTO;
import com.stas.user_service.DTO.TaskDTO;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class DeveloperService {

    private final TaskClient taskClient;
    private final FeedbackClient feedbackClient;

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;

    public DeveloperService(TaskClient taskClient,
                            FeedbackClient feedbackClient,
                            UserRepository userRepository,
                            SkillRepository skillRepository,
                            UserSkillRepository userSkillRepository) {
        this.taskClient = taskClient;
        this.feedbackClient = feedbackClient;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.userSkillRepository = userSkillRepository;
    }

    // -----------------------
    // Dashboard & Tasks
    // -----------------------

    /**
     * Compose a developer dashboard: task counts and lists from task-service.
     */
    public Map<String, Object> getDeveloperDashboardStats(Long developerId) {
        ensureUserExists(developerId);

        List<TaskDTO> myTasks = safeCallGetTasksByDeveloper(developerId);

        long total = myTasks.size();
        long overdue = myTasks.stream()
                .filter(t -> t.status != null && "OVERDUE".equalsIgnoreCase(t.status))
                .count();
        long inProgress = myTasks.stream()
                .filter(t -> t.status != null && (
                        "INPROGRESS".equalsIgnoreCase(t.status) ||
                        "ONGOING".equalsIgnoreCase(t.status) ||
                        "IN_REVIEW".equalsIgnoreCase(t.status)))
                .count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalTasks", total);
        stats.put("overdue", overdue);
        stats.put("inProgress", inProgress);
        stats.put("tasks", myTasks);

        return stats;
    }

    public List<TaskDTO> getMyTasks(Long developerId) {
        ensureUserExists(developerId);
        return safeCallGetTasksByDeveloper(developerId);
    }

    public List<TaskDTO> getAllTasks() {
        return safeCallGetAllTasks();
    }

    public TaskDTO getTaskById(Long taskId) {
        try {
            return taskClient.getTaskById(taskId);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch task: " + ex.getMessage());
        }
    }

    public TaskDTO updateTask(Long taskId, TaskDTO payload) {
        try {
            return taskClient.updateTask(taskId, payload);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update task: " + ex.getMessage());
        }
    }

    public void assignDeveloper(Long taskId, Long developerId) {
        ensureUserExists(developerId);
        try {
            taskClient.assignDeveloper(taskId, developerId);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to assign developer: " + ex.getMessage());
        }
    }

    public void removeDeveloper(Long taskId, Long developerId) {
        ensureUserExists(developerId);
        try {
            taskClient.removeDeveloper(taskId, developerId);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to remove developer: " + ex.getMessage());
        }
    }

    public void updateTaskStatus(Long taskId, String status) {
        try {
            taskClient.updateTaskStatus(taskId, status);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update task status: " + ex.getMessage());
        }
    }

    // -----------------------
    // Skills (local)
    // -----------------------

    public List<SkillDTO> getMySkills(Long developerId) {
        ensureUserExists(developerId);
        List<UserSkill> list = userSkillRepository.findByUserId(developerId);
        return list.stream()
                .map(us -> new SkillDTO(us.getSkill().getId(), us.getSkill().getName()))
                .collect(Collectors.toList());
    }

    public void addSkill(Long developerId, SkillDTO dto) {
        User user = userRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // skill must exist (or optionally create)
        Skill skill = skillRepository.findById(dto.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found"));

        // prevent duplicate
        boolean exists = userSkillRepository.existsByUserIdAndSkillId(developerId, dto.getId());
        if (exists) throw new ResponseStatusException(HttpStatus.CONFLICT, "Skill already added to user");

        UserSkill us = new UserSkill();
        us.setUser(user);
        us.setSkill(skill);
        userSkillRepository.save(us);
    }

    public void deleteSkill(Long developerId, Long skillId) {
        ensureUserExists(developerId);

        boolean exists = userSkillRepository.existsByUserIdAndSkillId(developerId, skillId);
        if (!exists) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not associated with user");

        userSkillRepository.deleteByUserIdAndSkillId(developerId, skillId);
    }

    // -----------------------
    // Feedback (via feedback-service)
    // -----------------------

    public List<FeedbackDTO> getFeedbackForDeveloper(Long developerId) {
        ensureUserExists(developerId);
        try {
            return feedbackClient.getFeedbacksByUser(developerId);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch feedbacks: " + ex.getMessage());
        }
    }

    public FeedbackDTO createFeedback(FeedbackDTO dto) {
        // Validate author and recipient if present
        if (dto.getAuthorId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "AuthorId required");
        userRepository.findById(dto.getAuthorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Author not found"));

        if (dto.getRecipientId() != null) {
            userRepository.findById(dto.getRecipientId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Recipient not found"));
        }

        try {
            return feedbackClient.createFeedback(dto);
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create feedback: " + ex.getMessage());
        }
    }

    // -----------------------
    // Helpers
    // -----------------------

    private void ensureUserExists(Long userId) {
        if (userId == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User id required");
        userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + userId));
    }

    private List<TaskDTO> safeCallGetTasksByDeveloper(Long developerId) {
        try {
            return taskClient.getTasksByDeveloper(developerId);
        } catch (Exception ex) {
            // wrap Feign / remote failures into a 502-like internal server error for now
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Failed to fetch tasks from task-service: " + ex.getMessage());
        }
    }

    private List<TaskDTO> safeCallGetAllTasks() {
        try {
            return taskClient.getAllTasks();
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Failed to fetch all tasks from task-service: " + ex.getMessage());
        }
    }
}
