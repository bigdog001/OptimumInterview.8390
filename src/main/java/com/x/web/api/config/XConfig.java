package com.x.web.api.config;

import lombok.Data;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ToString
@ConfigurationProperties(prefix = "x-config")
public class XConfig {
    private String cloudUserRsaPublicKey;
    private String cloudUserRsaPublicKeyURL;
    private String cloudDNSRsaPublicKeyURL;
    private String cloudUserAPIHost;
    private String bwsRsaPublicKeyURL;


    private int corePoolSize;
    private int maxPoolSize;
    private int queueCapacity;
    private String namePrefix;
}
