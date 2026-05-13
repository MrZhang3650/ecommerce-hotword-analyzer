package com.zcm.hotwordinsight.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zcm.hotwordinsight.entity.HotwordData;
import com.zcm.hotwordinsight.response.R;
import com.zcm.hotwordinsight.service.HotwordDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@Tag(name = "热词数据管理")
public class HotwordDataController {

    @Resource
    private HotwordDataService hotwordDataService;

    @Operation(summary = "获取热词数据列表")
    @PostMapping("/hotworddata/list")
    @SaCheckLogin
    @CrossOrigin
    public R<PageInfo<HotwordData>> list(@RequestBody HotwordData hotwordData,
                                          @RequestParam Integer pageNum,
                                          @RequestParam Integer pageSize) {
        LambdaQueryWrapper<HotwordData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(hotwordData.getTaskId() != null && hotwordData.getTaskId() > 0, HotwordData::getTaskId, hotwordData.getTaskId());
        wrapper.like(hotwordData.getKeyword() != null, HotwordData::getKeyword, hotwordData.getKeyword());
        wrapper.orderByDesc(HotwordData::getId);
        PageHelper.startPage(pageNum, pageSize);
        List<HotwordData> list = hotwordDataService.list(wrapper);
        PageInfo<HotwordData> pageInfo = new PageInfo<>(list);
        return R.data(pageInfo);
    }

    @Operation(summary = "根据ID获取热词数据详情")
    @PostMapping("/hotworddata/detail")
    @SaCheckLogin
    @CrossOrigin
    public R<HotwordData> detail(@RequestParam Long id) {
        HotwordData hotwordData = hotwordDataService.getById(id);
        return R.data(hotwordData);
    }

    @Operation(summary = "新增热词数据")
    @PostMapping("/hotworddata/add")
    @SaCheckLogin
    @CrossOrigin
    public R add(@RequestBody HotwordData hotwordData) {
        hotwordData.setCreateTime(new Date());
        hotwordDataService.save(hotwordData);
        return R.success("添加成功！");
    }

    @Operation(summary = "修改热词数据")
    @PostMapping("/hotworddata/update")
    @SaCheckLogin
    @CrossOrigin
    public R update(@RequestBody HotwordData hotwordData) {
        hotwordDataService.updateById(hotwordData);
        return R.success("修改成功！");
    }

    @Operation(summary = "删除热词数据")
    @PostMapping("/hotworddata/del")
    @SaCheckLogin
    @CrossOrigin
    public R del(@RequestParam List<Long> ids) {
        hotwordDataService.removeByIds(ids);
        return R.success("删除成功！");
    }
}