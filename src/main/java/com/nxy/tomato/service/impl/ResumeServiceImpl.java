package com.nxy.tomato.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nxy.tomato.entity.Resume;
import com.nxy.tomato.exception.BusinessException;
import com.nxy.tomato.mapper.ResumeMapper;
import com.nxy.tomato.service.ResumeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {

    private final ResumeMapper resumeMapper;

    @Value("${resume.upload-dir:F:/DIYcoding/tomato-study-backend/uploads}")
    private String uploadDir;

    @Value("${resume.max-size:10485760}")
    private long maxSize;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".pdf");
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of("application/pdf");

    @Override
    @Transactional
    public Resume upload(Long userId, MultipartFile file) {
        // 基础校验
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        if (file.getSize() > maxSize) {
            throw new BusinessException("文件不能超过 10MB");
        }

        // 校验文件类型（扩展名 + Content-Type 双重校验）
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.contains(".")) {
            throw new BusinessException("文件名不合法");
        }
        String ext = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BusinessException("只允许 PDF 文件格式");
        }
        if (!ALLOWED_CONTENT_TYPES.contains(file.getContentType())) {
            throw new BusinessException("文件类型不合法");
        }

        try {
            // 创建上传目录
            Path dir = Paths.get(uploadDir);
            if (!Files.exists(dir)) Files.createDirectories(dir);

            // 用 UUID 命名，保留后缀
            String savedName = UUID.randomUUID() + ext;

            // 写入磁盘
            Path target = dir.resolve(savedName);
            file.transferTo(target);

            // 组装简历对象
            Resume resume = new Resume();
            resume.setUserId(userId);
            resume.setFileName(originalName);
            resume.setFilePath("/uploads/" + savedName);
            resume.setFileSize(file.getSize());
            resume.setContentType(file.getContentType());

            resumeMapper.insert(resume);
            log.info("简历上传成功: userId={}, file={}", userId, originalName);

            return resume;

        } catch (IOException e) {
            log.error("保存文件失败", e);
            throw new BusinessException("文件保存失败");
        }
    }

    @Override
    public Resume getLatestResume(Long userId) {
        return resumeMapper.selectLatestByUserId(userId);
    }

    @Override
    @Transactional
    public void deleteById(Long userId, Long id) {
        Resume resume = resumeMapper.selectById(id);
        if (resume == null || !resume.getUserId().equals(userId)) {
            throw new BusinessException("简历不存在");
        }

        // 删除数据库记录
        resumeMapper.deleteById(id);

        // 删除物理文件
        try {
            String filePath = resume.getFilePath();
            if (filePath != null && filePath.startsWith("/uploads/")) {
                Path physicalPath = Paths.get(uploadDir, filePath.substring("/uploads/".length()));
                Files.deleteIfExists(physicalPath);
            }
        } catch (IOException e) {
            log.warn("删除物理文件失败: {}", resume.getFilePath(), e);
        }

        log.info("简历删除成功: userId={}, id={}", userId, id);
    }
}