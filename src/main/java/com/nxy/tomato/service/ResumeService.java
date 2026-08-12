package com.nxy.tomato.service;

import com.nxy.tomato.entity.Resume;
import org.springframework.web.multipart.MultipartFile;

public interface ResumeService {
    Resume upload(Long userId, MultipartFile file);
    Resume getLatestResume(Long userId);
    void deleteById(Long userId, Long id);
}
