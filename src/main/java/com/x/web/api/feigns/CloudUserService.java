package com.x.web.api.feigns;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "cloudUserService",url = "https://userapi.cloud-ip.net")
public interface CloudUserService {

    @RequestMapping(value = "/verifyUserToken", method = RequestMethod.POST)
    boolean verifyUserToken(@RequestParam("access_token") String access_token);

    @RequestMapping(value = "/verifyBusinessToken", method = {RequestMethod.POST})
    boolean verifyBusinessToken(@RequestParam("access_token") String access_token);

    @RequestMapping(value = "/verifyAdminToken", method = {RequestMethod.POST})
    boolean verifyAdminToken(@RequestParam("access_token") String access_token);


}
