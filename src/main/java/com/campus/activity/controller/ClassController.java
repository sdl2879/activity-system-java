package com.campus.activity.controller;

import com.campus.activity.common.Result;
import com.campus.activity.entity.ClassInfo;
import com.campus.activity.service.ClassInfoService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 班级管理控制器
 * 路径：/api/class
 */
@Slf4j
@RestController
@RequestMapping("/api/class")
@CrossOrigin(originPatterns = "*", allowedHeaders = "*", methods = {
        RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE
})
public class ClassController {

    @Resource
    private ClassInfoService classInfoService;

    /**
     * 查询所有班级 (支持分页参数)
     * GET /api/class/list
     */
    @GetMapping("/list")
    public Result<List<ClassInfo>> list(@RequestParam(required = false) Long majorId) {
        log.info("查询班级列表，专业ID: {}", majorId);

        // 如果传了 majorId，则按专业筛选；否则查全部
        List<ClassInfo> classList;
        if (majorId != null && majorId > 0) {
            classList = classInfoService.lambdaQuery()
                    .eq(ClassInfo::getMajorId, majorId)
                    .list();
        } else {
            classList = classInfoService.list();
        }

        return Result.success(classList);
    }

    /**
     * 根据专业ID查询班级 (级联专用)
     * GET /api/class/listByMajor/{majorId}
     */
    @GetMapping("/listByMajor/{majorId}")
    public Result<List<ClassInfo>> listByMajor(@PathVariable Long majorId) {
        if (majorId == null || majorId <= 0) {
            return Result.error("专业ID非法");
        }
        log.info("查询专业{}下的班级", majorId);
        List<ClassInfo> classList = classInfoService.lambdaQuery()
                .eq(ClassInfo::getMajorId, majorId)
                .list();
        return Result.success(classList);
    }

    /**
     * 获取详情
     * GET /api/class/{id}
     */
    @GetMapping("/{id}")
    public Result<ClassInfo> getById(@PathVariable Long id) {
        if (id == null || id <= 0) {
            return Result.error("ID非法");
        }
        ClassInfo classInfo = classInfoService.getById(id);
        if (classInfo == null) {
            return Result.error("未找到该班级");
        }
        return Result.success(classInfo);
    }

    /**
     * 新增
     * POST /api/class
     */
    @PostMapping
    public Result<Boolean> save(@RequestBody ClassInfo classInfo) {
        if (classInfo == null || classInfo.getClassName() == null || classInfo.getClassName().trim().isEmpty()) {
            return Result.error("班级名称不能为空");
        }
        if (classInfo.getMajorId() == null || classInfo.getMajorId() <= 0) {
            return Result.error("所属专业ID不能为空");
        }
        boolean success = classInfoService.save(classInfo);
        return Result.success(success);
    }

    /**
     * 修改
     * PUT /api/class
     */
    @PutMapping
    public Result<Boolean> update(@RequestBody ClassInfo classInfo) {
        if (classInfo == null || classInfo.getId() == null || classInfo.getId() <= 0) {
            return Result.error("班级ID不能为空");
        }
        if (classInfo.getClassName() == null || classInfo.getClassName().trim().isEmpty()) {
            return Result.error("班级名称不能为空");
        }
        boolean success = classInfoService.updateById(classInfo);
        return Result.success(success);
    }

    /**
     * 删除
     * DELETE /api/class/{id}
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        if (id == null || id <= 0) {
            return Result.error("ID非法");
        }
        boolean success = classInfoService.removeById(id);
        return Result.success(success);
    }
}