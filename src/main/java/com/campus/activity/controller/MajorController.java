package com.campus.activity.controller;

import com.campus.activity.common.Result;
import com.campus.activity.entity.Major;
import com.campus.activity.service.MajorService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 专业管理控制器
 * 路径：/api/major
 */
@Slf4j
@RestController
@RequestMapping("/api/major")
@CrossOrigin(originPatterns = "*", allowedHeaders = "*", methods = {
        RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE
})
public class MajorController {

    @Resource
    private MajorService majorService;

    /**
     * 查询所有专业 (支持按学院筛选)
     * GET /api/major/list
     */
    @GetMapping("/list")
    public Result<List<Major>> list(@RequestParam(required = false) Long collegeId) {
        log.info("查询专业列表，学院ID: {}", collegeId);

        List<Major> majorList;
        if (collegeId != null && collegeId > 0) {
            majorList = majorService.lambdaQuery()
                    .eq(Major::getCollegeId, collegeId)
                    .list();
        } else {
            majorList = majorService.list();
        }
        return Result.success(majorList);
    }

    /**
     * 根据学院ID查询专业 (级联专用)
     * GET /api/major/listByCollege/{collegeId}
     */
    @GetMapping("/listByCollege/{collegeId}")
    public Result<List<Major>> listByCollege(@PathVariable Long collegeId) {
        if (collegeId == null || collegeId <= 0) {
            return Result.error("学院ID非法");
        }
        log.info("查询学院{}下的专业", collegeId);
        List<Major> majorList = majorService.lambdaQuery()
                .eq(Major::getCollegeId, collegeId)
                .list();
        return Result.success(majorList);
    }

    /**
     * 获取详情
     * GET /api/major/{id}
     */
    @GetMapping("/{id}")
    public Result<Major> getById(@PathVariable Long id) {
        if (id == null || id <= 0) {
            return Result.error("专业ID非法");
        }
        Major major = majorService.getById(id);
        if (major == null) {
            return Result.error("未找到该专业");
        }
        return Result.success(major);
    }

    /**
     * 新增
     * POST /api/major
     */
    @PostMapping
    public Result<Boolean> save(@RequestBody Major major) {
        if (major == null || major.getMajorName() == null || major.getMajorName().trim().isEmpty()) {
            return Result.error("专业名称不能为空");
        }
        if (major.getCollegeId() == null || major.getCollegeId() <= 0) {
            return Result.error("所属学院ID不能为空");
        }
        boolean success = majorService.save(major);
        return Result.success(success);
    }

    /**
     * 修改
     * PUT /api/major
     */
    @PutMapping
    public Result<Boolean> update(@RequestBody Major major) {
        if (major == null || major.getId() == null || major.getId() <= 0) {
            return Result.error("专业ID不能为空");
        }
        if (major.getMajorName() == null || major.getMajorName().trim().isEmpty()) {
            return Result.error("专业名称不能为空");
        }
        boolean success = majorService.updateById(major);
        return Result.success(success);
    }

    /**
     * 删除
     * DELETE /api/major/{id}
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        if (id == null || id <= 0) {
            return Result.error("专业ID非法");
        }
        boolean success = majorService.removeById(id);
        return Result.success(success);
    }
}