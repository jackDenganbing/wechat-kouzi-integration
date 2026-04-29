package com.example.wechat.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    // 扣子服务配置
    @Value("${kouzi.api.url:https://api.kouzi.com}")
    private String kouziApiUrl;
    
    @Value("${kouzi.bot.id:7628066064546398208}")
    private String botId;
    
    // 微信公众号配置
    @Value("${wechat.token:your_wechat_token}")
    private String wechatToken;
    
    @Value("${wechat.app.id:your_app_id}")
    private String appId;
    
    @Value("${wechat.app.secret:your_app_secret}")
    private String appSecret;
    
    // getter方法
    public String getKouziApiUrl() { return kouziApiUrl; }
    public String getBotId() { return botId; }
    public String getWechatToken() { return wechatToken; }
    public String getAppId() { return appId; }
    public String getAppSecret() { return appSecret; }
}