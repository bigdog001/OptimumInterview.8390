package com.x.web.api.MyOptimumInterView.mapper;

import com.x.web.api.MyOptimumInterView.beans.BigTableEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface BigTableMapper extends BaseMapper<BigTableEntity> {
    Integer initData(@Param("datas") List<BigTableEntity> datas);


    @Select("CALL emp_workhours_summary()")
    List<Map<String, Object>> callWorkHoursSummary();

    @Select("SELECT COUNT(ID) FROM `BIG_TABLE`")
    Long countTableRecords();

    @Select("SELECT * FROM BIG_TABLE ORDER BY ID ASC LIMIT #{page_size} OFFSET #{off_set}")
    List<BigTableEntity>getRecords(@Param("page_size")int pageSize, @Param("off_set")int offset);

}
