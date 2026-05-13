package com.zcm.hotwordinsight.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zcm.hotwordinsight.entity.ClusterTask;
import com.zcm.hotwordinsight.entity.HotwordData;
import com.zcm.hotwordinsight.response.R;
import com.zcm.hotwordinsight.service.ClusterTaskService;
import com.zcm.hotwordinsight.service.HotwordDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "聚类任务管理")
public class ClusterTaskController {

    @Resource
    private ClusterTaskService clusterTaskService;

    @Resource
    private HotwordDataService hotwordDataService;

    @Operation(summary = "获取聚类任务列表")
    @PostMapping("/task/list")
    @SaCheckLogin
    @CrossOrigin
    public R<PageInfo<ClusterTask>> list(@RequestParam Integer pageNum,
                                          @RequestParam Integer pageSize) {
        LambdaQueryWrapper<ClusterTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(ClusterTask::getId);
        PageHelper.startPage(pageNum, pageSize);
        List<ClusterTask> list = clusterTaskService.list(wrapper);
        PageInfo<ClusterTask> pageInfo = new PageInfo<>(list);
        return R.data(pageInfo);
    }

    @Operation(summary = "根据ID获取聚类任务详情")
    @PostMapping("/task/detail")
    @SaCheckLogin
    @CrossOrigin
    public R<ClusterTask> detail(@RequestParam Long id) {
        ClusterTask task = clusterTaskService.getById(id);
        return R.data(task);
    }

    @Operation(summary = "删除聚类任务（同时删除关联的热词数据）")
    @PostMapping("/task/del")
    @SaCheckLogin
    @CrossOrigin
    @Transactional(rollbackFor = Exception.class)
    public R del(@RequestParam List<Long> ids) {
        for (Long taskId : ids) {
            LambdaQueryWrapper<HotwordData> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(HotwordData::getTaskId, taskId);
            hotwordDataService.remove(wrapper);
        }
        clusterTaskService.removeByIds(ids);
        return R.success("删除成功！");
    }
}