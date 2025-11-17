package com.stas.user_service.feignClinets;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.stas.user_service.DTO.FeedbackDTO;

@FeignClient(name = "feedback-service", url = "${clients.feedback-service.url:}")
public interface FeedbackClient {

    @GetMapping("/api/feedback/project/{projectId}")
    List<FeedbackDTO> getFeedbacksByProject(@PathVariable("projectId") Long projectId);

    @GetMapping("/api/feedback/task/{taskId}")
    List<FeedbackDTO> getFeedbacksByTask(@PathVariable("taskId") Long taskId);

    @GetMapping("/api/feedback/user/{userId}")
    List<FeedbackDTO> getFeedbacksByUser(@PathVariable("userId") Long userId);

    @PostMapping("/api/feedback")
    FeedbackDTO createFeedback(@RequestBody FeedbackDTO dto);
}

