package com.x.web.api.config;
import java.io.*;
import java.security.*;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;
import com.CloudUserSDK.auth.CloudUserAuthService;
import com.CloudUserSDK.auth.impl.MyCloudUserAuthService;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.mycomm.itool.security.FactorAccessManager;
import com.mycomm.itool.security.TokenBasedFactorAccessManager;
import com.x.web.api.MyOptimumInterView.controller.MyOptimumWebSocketHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import com.mycomm.YesHttp.core.*;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.reactive.handler.SimpleUrlHandlerMapping;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.server.support.WebSocketHandlerAdapter;
import java.util.Map;

@PropertySource(value = {"classpath:/project_info.properties"})
@Configuration
@EnableConfigurationProperties({XConfig.class})
@Slf4j
public class JConfig {

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        mapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.registerModule(new JavaTimeModule());
        return mapper;
    }
    @Bean
    public SimpleUrlHandlerMapping handlerMapping(MyOptimumWebSocketHandler chatHandler) {
        Map<String, WebSocketHandler> map = Map.of(
                "/doMessage", chatHandler   // WebSocket connection URL： ws://localhost:port/doMessage
        );
        SimpleUrlHandlerMapping mapping = new SimpleUrlHandlerMapping();
        mapping.setUrlMap(map);
        mapping.setOrder(1);
        return mapping;
    }

    @Bean
    public WebSocketHandlerAdapter handlerAdapter() {
        return new WebSocketHandlerAdapter();
    }

    @Bean(name = "bwsAsyncServiceExecutor")
    public ThreadPoolTaskExecutor asyncServiceExecutor(XConfig xConfig){
        ThreadPoolTaskExecutor threadPoolTaskExecutor = new ThreadPoolTaskExecutor();
        threadPoolTaskExecutor.setCorePoolSize(xConfig.getCorePoolSize());
        threadPoolTaskExecutor.setMaxPoolSize(xConfig.getMaxPoolSize());
        threadPoolTaskExecutor.setQueueCapacity(xConfig.getQueueCapacity());
        threadPoolTaskExecutor.setKeepAliveSeconds(3);
        threadPoolTaskExecutor.setThreadNamePrefix(xConfig.getNamePrefix());
        // rejection-policy：当pool已经达到max size的时候，如何处理新任务,CALLER_RUNS：不在新线程中执行任务，而是由调用者所在的线程来执行
        threadPoolTaskExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        threadPoolTaskExecutor.initialize();
        return threadPoolTaskExecutor;
    }

    @Bean("cloudUserAuthService")
    public CloudUserAuthService getCloudUserAuthService(XConfig cloudConfig) {
        return MyCloudUserAuthService.getCloudUserService(cloudConfig.getCloudUserAPIHost());
    }

    @Bean
    @ConditionalOnMissingBean
    public HttpMessageConverters messageConverters(ObjectProvider<HttpMessageConverter<?>> converters) {
        return new HttpMessageConverters(converters.orderedStream().collect(Collectors.toList()));
    }

    @Bean
    public FactorAccessManager initialAccessManager() {
        return new TokenBasedFactorAccessManager();
    }

    private static final String rsa_public_keys_dir = System.getProperty("user.home") + File.separator + ".rsa.public.keys";
    private static final File keys_dir = new File(rsa_public_keys_dir);


    @Bean(name = "cloudUserPublicKey")
    public PublicKey loadCloudUserPublicKey(XConfig cloudSecurityConfig) throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        PublicKey remotePublicKey = getRemotePublicKey(cloudSecurityConfig.getCloudUserRsaPublicKeyURL());
        if (remotePublicKey != null) {
            return remotePublicKey;
        }
        Resource resource = new DefaultResourceLoader().getResource(cloudSecurityConfig.getCloudUserRsaPublicKey());
        return loadPublicKeyFrom(resource.getInputStream());
    }

    private PublicKey getRemotePublicKey(String publicKeysUrl) throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        if (!"".equals(publicKeysUrl) && (publicKeysUrl.startsWith("http://") || publicKeysUrl.startsWith("https://"))) {
            String downloadedPublicKeyName = publicKeysUrl.substring(publicKeysUrl.lastIndexOf("/") + 1);
            File publicKeyFile = new File(rsa_public_keys_dir + File.separator + downloadedPublicKeyName);
            if (!publicKeyFile.exists()) {
                log.info("{} does not exists,try to download!", downloadedPublicKeyName);
                downloadPublicKeys(publicKeysUrl);
            } else {
                log.info("{} already exists!", downloadedPublicKeyName);
            }
            return loadPublicKeyFrom(new FileInputStream(publicKeyFile));
        }
        return null;
    }


    private void downloadPublicKeys(String url4Keys) {
        if (!keys_dir.exists()) {
            keys_dir.mkdir();
        }

        Request request = new StringRequest(HttpMethod.GET, url4Keys,

                new FileDownLoadResponse(rsa_public_keys_dir, null, new Response.DownLoadUpLoadListener() {
                    @Override
                    public void onProgressing(double rate) {
                        //log.info("the download rate :" + rate);
                    }

                }, url4Keys.substring(url4Keys.lastIndexOf("/") + 1)) {
                    @Override
                    public void responseMe(String newFileNameSimple) {
                        log.info("url:{},the downloaded public key file name:{}", url4Keys, newFileNameSimple);
                    }
                }, null, null, Request.Protocol.HTTP);
        YesHttpEngine.getYesHttpEngine().send(request);
    }

    private PublicKey loadPublicKeyFrom(InputStream fis) throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int theByte = 0;
        while ((theByte = fis.read()) != -1) {
            baos.write(theByte);
        }
        fis.close();

        byte[] keyBytes = baos.toByteArray();
        baos.close();
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        PublicKey publicKey = keyFactory.generatePublic(keySpec);
        return publicKey;
    }


}
