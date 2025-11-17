package com.stas.user_service.DTO;



import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class TaskDTO {
    public Long id;
    public String title;
    public String description;
    public String status; // TaskStatus as string
    public LocalDate dueDate;
    public Long projectId;
    public Long managerId;
    public List<Long> assignedDeveloperIds;
    public List<Long> requiredSkillIds;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
    // constructors/getters/setters omitted for brevity — add as needed
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public LocalDate getDueDate() {
		return dueDate;
	}
	public void setDueDate(LocalDate dueDate) {
		this.dueDate = dueDate;
	}
	public Long getProjectId() {
		return projectId;
	}
	public void setProjectId(Long projectId) {
		this.projectId = projectId;
	}
	public Long getManagerId() {
		return managerId;
	}
	public void setManagerId(Long managerId) {
		this.managerId = managerId;
	}
	public List<Long> getAssignedDeveloperIds() {
		return assignedDeveloperIds;
	}
	public void setAssignedDeveloperIds(List<Long> assignedDeveloperIds) {
		this.assignedDeveloperIds = assignedDeveloperIds;
	}
	public List<Long> getRequiredSkillIds() {
		return requiredSkillIds;
	}
	public void setRequiredSkillIds(List<Long> requiredSkillIds) {
		this.requiredSkillIds = requiredSkillIds;
	}
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}
	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}
	
}

