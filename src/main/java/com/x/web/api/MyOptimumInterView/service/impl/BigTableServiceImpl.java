package com.x.web.api.MyOptimumInterView.service.impl;

import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.x.web.api.MyOptimumInterView.mapper.BigTableMapper;
import com.x.web.api.MyOptimumInterView.beans.BigTableEntity;
import com.x.web.api.MyOptimumInterView.service.BigTableService;


@Service("bigTableService")
public class BigTableServiceImpl extends ServiceImpl<BigTableMapper, BigTableEntity> implements BigTableService {


    @Async("bwsAsyncServiceExecutor")
    @Scheduled(cron = "0 0 0 * * MON")     // Monday 00:00 to execute the function
    public void doHoursReports() {
        getBaseMapper().callWorkHoursSummary();
    }

    @Override
    public void initData(int size) {
        getBaseMapper().initData(buildData(size));
    }

    @Override
    public Long countTableRecords() {
        return getBaseMapper().countTableRecords();
    }

    @Override
    public List<BigTableEntity> getList(int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        return getBaseMapper().getRecords(pageSize,offset);
    }

    private List<BigTableEntity>buildData(int size){
        List<BigTableEntity> x = new ArrayList<BigTableEntity>();
        for(int i=0;i<size;i++){
           int y = new Random().nextInt(1, 1000000);
            x.add(BigTableEntity.builder()
                    .title("title "+y)
                    .msg("message "+y)
                    .status(0)
                    .build());
        }
        return x;
    }
}
