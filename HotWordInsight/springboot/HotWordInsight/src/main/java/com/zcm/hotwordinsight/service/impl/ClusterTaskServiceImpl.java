package com.zcm.hotwordinsight.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcm.hotwordinsight.entity.ClusterTask;
import com.zcm.hotwordinsight.mapper.ClusterTaskMapper;
import com.zcm.hotwordinsight.service.ClusterTaskService;
import org.springframework.stereotype.Service;

@Service
public class ClusterTaskServiceImpl extends ServiceImpl<ClusterTaskMapper, ClusterTask> implements ClusterTaskService {
}