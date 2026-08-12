package com.nxy.tomato.controller;

import com.nxy.tomato.common.Result;
import com.nxy.tomato.entity.Resume;
import com.nxy.tomato.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    // 上传简历
    @PostMapping
    public Result<Resume> upload(@RequestParam("file") MultipartFile file) {
        return Result.success(resumeService.upload(1L, file));
    }

    // 获取当前用户的最新简历
    @GetMapping("/latest")
    public Result<Resume> latest() {
        return Result.success(resumeService.getLatestResume(1L));
    }

    // 删除简历
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resumeService.deleteById(1L, id);
        return Result.success(null);
    }
}