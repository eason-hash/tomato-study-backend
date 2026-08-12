package com.nxy.tomato.controller.blog;

import com.nxy.tomato.common.Result;
import com.nxy.tomato.entity.Material;
import com.nxy.tomato.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @GetMapping
    public Result<List<Material>> list(@RequestParam(required = false) Long topicId) {
        if (topicId != null) {
            return Result.success(materialService.getByTopicId(topicId));
        }
        return Result.success(materialService.getAll());
    }

    @PostMapping
    public Result<Material> add(@RequestBody Material material) {
        return Result.success(materialService.add(material));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        materialService.delete(id);
        return Result.success(null);
    }
}
