package com.x.web.api.MyOptimumInterView.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.x.web.api.MyOptimumInterView.beans.BigTableEntity;

import java.util.List;
import java.util.Map;

public interface BigTableService extends IService<BigTableEntity> {
    void initData(int size);
    Long countTableRecords();
    List<BigTableEntity> getList(int page, int pageSize);
}

