package com.zcm.hotwordinsight.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zcm.hotwordinsight.entity.HotwordData;
import com.zcm.hotwordinsight.mapper.HotwordDataMapper;
import com.zcm.hotwordinsight.service.HotwordDataService;
import org.springframework.stereotype.Service;

@Service
public class HotwordDataServiceImpl extends ServiceImpl<HotwordDataMapper, HotwordData> implements HotwordDataService {
}