package com.x.web.api.test;

import com.x.web.api.JXServerApplication;
import com.x.web.api.MyOptimumInterView.beans.BigTableEntity;
import com.x.web.api.MyOptimumInterView.mapper.BigTableMapper;
import com.x.web.api.MyOptimumInterView.service.BigTableService;
import com.x.web.api.MyOptimumInterView.service.OptimumMultiThread;
import com.x.web.api.config.XConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;

import java.util.List;


/**
 *
 * @author
 */
@SpringBootTest(classes = {JXServerApplication.class})
// mvn clean -DskipTests=false test -Dtest=JXServerApplicationTests#useless
@Slf4j
@DisplayName("JCloudServer testing.....")
public class JXServerApplicationTests {

    @Autowired
    private XConfig xConfig;

    @Autowired
    private BigTableService bigTableService;

    @Autowired
    private BigTableMapper bigTableMapper;

    @Autowired
    private OptimumMultiThread optimumMultiThread;


    // mvn clean -DskipTests=false test -Dtest=JXServerApplicationTests#doMyTest
    @Test
    public void doMyTest(){
        //bigTableService.initData(100000);
        int pageSize = 100;
        int pageNumber = 5;
        Long total = bigTableService.countTableRecords();
        List<BigTableEntity> list = bigTableService.getList(pageNumber, pageSize);
        log.info("total:{},list:{},totalPage:{}",total,list,total/pageSize);
    }

 // mvn clean -DskipTests=false test -Dtest=JXServerApplicationTests#procedureTest
    @Test
    public void procedureTest(){
        log.info("procedureTest:{}",bigTableMapper.callWorkHoursSummary());
    }

 // mvn clean -DskipTests=false test -Dtest=JXServerApplicationTests#multiThreadTest
    @Test
    public void multiThreadTest(){
        optimumMultiThread.doMultiThread();
    }

}
