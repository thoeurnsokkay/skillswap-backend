package com.skillswap.service;

import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.model.dto.request.SkillRequest;
import com.skillswap.model.dto.response.SkillResponse;
import com.skillswap.model.entity.Skill;
import com.skillswap.model.entity.User;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    public List<SkillResponse> getAllSkills(String type, String keyword) {
        List<Skill> skills;
        if (keyword != null && !keyword.isBlank()) {
            skills = skillRepository.searchBySkillName(keyword);
        } else if (type != null && !type.isBlank()) {
            skills = skillRepository.findByType(type.toUpperCase());
        } else {
            skills = skillRepository.findAll();
        }
        return skills.stream().map(SkillResponse::from).collect(Collectors.toList());
    }

    public List<SkillResponse> getSkillsByUser(Long userId) {
        return skillRepository.findByUserId(userId).stream()
                .map(SkillResponse::from).collect(Collectors.toList());
    }

    public List<String> getAllCategories() {
        return skillRepository.findAllCategories();
    }

    public SkillResponse addSkill(SkillRequest.Create request, Long currentUserId) {
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Skill skill = Skill.builder()
                .user(user)
                .skillName(request.getSkillName())
                .category(request.getCategory())
                .type(request.getType())
                .level(request.getLevel())
            .moderationStatus("PENDING")
                .build();

        return SkillResponse.from(skillRepository.save(skill));
    }

    public SkillResponse updateSkill(Long skillId, SkillRequest.Update request, Long currentUserId) {
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + skillId));

        if (!skill.getUser().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only update your own skills");
        }

        if (request.getSkillName() != null) skill.setSkillName(request.getSkillName());
        if (request.getCategory() != null) skill.setCategory(request.getCategory());
        if (request.getType() != null) skill.setType(request.getType());
        if (request.getLevel() != null) skill.setLevel(request.getLevel());

        return SkillResponse.from(skillRepository.save(skill));
    }

    public void deleteSkill(Long skillId, Long currentUserId) {
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + skillId));
        if (!skill.getUser().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You can only delete your own skills");
        }
        skillRepository.deleteById(skillId);
    }
}
