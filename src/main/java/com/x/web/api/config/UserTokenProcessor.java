package com.x.web.api.config;

import com.CloudUserSDK.auth.CloudUserAuthService;
import com.mycomm.itool.SystemUtil;
import com.mycomm.itool.security.RSAVerify;
import com.mycomm.itool.utils.R;
import com.x.web.api.feigns.CloudUserService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.Signature;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.lang.reflect.Method;
import java.security.PublicKey;

import static com.x.web.api.config.UserTokenTimeLimit.NEVER_EXPIRED;
import static com.x.web.api.config.UserTokenTimeLimit.REAL_TIME;
import static com.x.web.api.utils.XError.CLOUDUSER_SIGN_FAILED;


@Aspect
@Component
@Slf4j
public class UserTokenProcessor {

    @Autowired
    @Qualifier("cloudUserPublicKey")
    private PublicKey cloudUserPublicKey;

    @Autowired
    private CloudUserService cloudUserService;

    @Around(value = "@annotation(com.x.web.api.config.UserTokenRequired)")
    public Mono<Object> doBefore(ProceedingJoinPoint joinPoint) throws Throwable {
        if (isTokenGoodToUse(joinPoint)) {
            log.info("Token is Good To Use");
            return (Mono<Object>) joinPoint.proceed();
        } else {
            log.info("Token is NOT Good To Use");
            return Mono.just(R.error(CLOUDUSER_SIGN_FAILED.getCode(), CLOUDUSER_SIGN_FAILED.getMsg()));
        }
    }

    private boolean isTokenGoodToUse(ProceedingJoinPoint joinPoint) {
        Signature signature = joinPoint.getSignature();
        if (!(signature instanceof MethodSignature)) {
            log.error("annotation is not in method .");
            return false;
        }
        MethodSignature sig = (MethodSignature) signature;
        Method method = sig.getMethod();
        UserTokenRequired tokenRequired = method.getAnnotation(UserTokenRequired.class);
        if (tokenRequired == null) {
            log.error("UserTokenRequired anontation is null .");
            return false;
        }
        TokenType type = tokenRequired.type();
        UserTokenTimeLimit timeLimit = tokenRequired.time();
        log.info("tokenType is:{}, TokenTimeLimit is :{}", type, timeLimit);


        Object[] args = joinPoint.getArgs();
        ServerWebExchange exchange = null;
        for (Object arg : args) {
            if (arg instanceof ServerWebExchange) {
                exchange = (ServerWebExchange) arg;
                break;
            }
        }
        if (exchange == null) {
            log.error("ServerWebExchange instance is not presented .");
            return false;
        }
        String accessToken = exchange.getRequest().getQueryParams().getFirst("access_token");
        if (SystemUtil.isTxtEmpty(accessToken)) {
            accessToken = exchange.getRequest().getHeaders().getFirst("Authorization");
        }

        if (SystemUtil.isTxtEmpty(accessToken)) {
            log.error("AccessToken is null in request:{}",accessToken);
            return false;
        }

        String tokenSignature = exchange.getRequest().getQueryParams().getFirst("signature");
        if (SystemUtil.isTxtEmpty(tokenSignature)) {
            tokenSignature = exchange.getRequest().getHeaders().getFirst("signature");
        }
        if (SystemUtil.isTxtEmpty(tokenSignature)) {
            log.error("tokenSignature is null in request.");
            return false;
        }
        boolean verified = false;
        if (TokenType.USER.equals(type)) {
            verified = RSAVerify.verifyBase58Signature(accessToken, tokenSignature, cloudUserPublicKey);
        }else if(TokenType.ADMIN_USER.equals(type)){
            verified = RSAVerify.verifyBase58Signature(accessToken+".admin", tokenSignature, cloudUserPublicKey);
        } else if (TokenType.BUSINESS_USER.equals(type)) {
            verified = RSAVerify.verifyBase58Signature(accessToken+".business", tokenSignature, cloudUserPublicKey);
        }
        log.info(verified ? "Signature verified." : "Signature did not match.");
        if (!verified) {
            return false;
        }
        if (TokenType.ADMIN_USER.equals(type)) {
            log.info("sending request to cloudUser tokenServer to make authentication accomplishment for ADMIN_USER...");
            return cloudUserService.verifyAdminToken(accessToken);
        }

        if (NEVER_EXPIRED.equals(timeLimit)) {
            log.info("accessToken never expiring...");
            return true;
        }

        if (REAL_TIME.equals(timeLimit)) {
            if (TokenType.USER.equals(type)) {
                log.info("sending request to cloudUser tokenServer to make authentication accomplishment for normal USER...");
                return cloudUserService.verifyUserToken(accessToken);
            } else if (TokenType.BUSINESS_USER.equals(type)) {
                log.info("sending request to cloudUser tokenServer to make authentication accomplishment for BUSINESS_USER...");
                return cloudUserService.verifyBusinessToken(accessToken);
            }
            return false;
        }

        String verified_on = exchange.getRequest().getQueryParams().getFirst("verified_on");
        String verified_on_sig = exchange.getRequest().getQueryParams().getFirst("verified_on_signature");
        String time_zone = exchange.getRequest().getQueryParams().getFirst("zone_id");
        if (StringUtils.isEmpty(verified_on) || StringUtils.isEmpty(verified_on_sig)) {
            log.error("verified_on or verified_on_sig is null in request.");
            return false;
        }

        String tokenFormula = "";
        if (TokenType.USER.equals(type)) {
            tokenFormula = accessToken + "." + verified_on;
        }else if(TokenType.ADMIN_USER.equals(type)){
            tokenFormula = accessToken + ".platform." + verified_on;
        } else if (TokenType.BUSINESS_USER.equals(type)) {
            tokenFormula = accessToken + ".business." + verified_on;
        }

        if (!RSAVerify.verifyBase58Signature(tokenFormula, verified_on_sig, cloudUserPublicKey)) {
            log.error("TimeBased token signature verification failed.");
            return false;
        }
        if (!REAL_TIME.equals(timeLimit)) {
            long verified_on_long = Long.valueOf(verified_on);
            long time_diff = System.currentTimeMillis() - verified_on_long;
            if (time_diff > 0 && time_diff <= timeLimit.getTimeValue()) {
                log.info("Fast authentication OK.");
                return true;
            } else {
                log.error("Fast authentication FAILED.");
                return false;
            }
        }
        log.error("UNKNOWN ERROR in userTokenProcessor.");
        return false;
    }

}
