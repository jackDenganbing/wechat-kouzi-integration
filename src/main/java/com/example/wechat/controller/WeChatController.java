package com.example.wechat.controller;

import com.example.wechat.config.AppConfig;
import com.example.wechat.service.WeChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

@RestController
@RequestMapping("/wechat")
public class WeChatController {
    private final AppConfig appConfig;
    private final WeChatService weChatService;
    
    @Autowired
    public WeChatController(AppConfig appConfig, WeChatService weChatService) {
        this.appConfig = appConfig;
        this.weChatService = weChatService;
    }
    
    @GetMapping
    public String verifyServer(String signature, String timestamp, String nonce, String echostr) {
        """验证服务器配置"""
        String[] arr = new String[]{appConfig.getWechatToken(), timestamp, nonce};
        Arrays.sort(arr);
        StringBuilder sb = new StringBuilder();
        for (String s : arr) {
            sb.append(s);
        }
        
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(sb.toString().getBytes());
            StringBuilder hexStr = new StringBuilder();
            for (byte b : digest) {
                hexStr.append(String.format("%02x", b));
            }
            
            if (hexStr.toString().equals(signature)) {
                return echostr;
            }
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return "Invalid signature";
    }
    
    @PostMapping
    public String handleMessage() throws IOException {
        """处理微信消息"""
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        BufferedReader reader = request.getReader();
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        
        return weChatService.handleMessage(sb.toString());
    }
}