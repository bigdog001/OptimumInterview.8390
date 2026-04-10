package com.x.web.api.config;


import com.mycomm.itool.security.FactorAccessManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AccessScanner {

    @Autowired
    private FactorAccessManager factorAccessManager;

    @Scheduled(fixedRate = 60000)
    public void scan(){
        factorAccessManager.resetFactor();
    }
}