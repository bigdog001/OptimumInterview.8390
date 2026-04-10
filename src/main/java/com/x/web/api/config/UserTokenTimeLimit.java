package com.x.web.api.config;

public enum UserTokenTimeLimit {
    REAL_TIME(-1L),TOLERANT_2MINs(1000*60*2L),TOLERANT_5MINs(1000*60*5L),TOLERANT_10MINs(1000*60*10L),NEVER_EXPIRED(0L);
    private final Long val;
    UserTokenTimeLimit(Long time) {
        this.val = time;
    }
    public Long getTimeValue(){
        return this.val;
    }
}
