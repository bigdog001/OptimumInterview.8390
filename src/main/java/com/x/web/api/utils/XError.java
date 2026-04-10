package com.x.web.api.utils;

public enum XError {

    INVALID_EMAIL("1001","invalid email!"),
    CLOUDUSER_SIGN_FAILED("1011","Verify signature failed, 验签失败"),
    useless("100x","The domain already been taken");
    private String code;
    private String msg;

    XError(String cde,String message) {
        this.code = cde;
        this.msg = message;
    }

    public String getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
