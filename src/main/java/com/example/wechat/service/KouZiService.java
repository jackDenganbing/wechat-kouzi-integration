package com.example.wechat.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.wechat.config.AppConfig;

import java.io.IOException;

@Service
public class KouZiService {
    private final OkHttpClient client = new OkHttpClient();
    private final AppConfig appConfig;
    
    @Autowired
    public KouZiService(AppConfig appConfig) {
        this.appConfig = appConfig;
    }
    
    public String sendChat(String userId, String message) throws IOException {
        """发送聊天消息"""
        String url = appConfig.getKouziApiUrl() + "/chat";
        
        JSONObject payload = new JSONObject();
        payload.put("bot_id", appConfig.getBotId());
        payload.put("user_id", userId);
        payload.put("stream", false);
        payload.put("auto_save_history", true);
        
        JSONArray additionalMessages = new JSONArray();
        JSONObject msg = new JSONObject();
        msg.put("role", "user");
        msg.put("content", message);
        msg.put("content_type", "text");
        additionalMessages.add(msg);
        payload.put("additional_messages", additionalMessages);
        
        RequestBody body = RequestBody.create(
            MediaType.parse("application/json; charset=utf-8"),
            payload.toJSONString()
        );
        
        Request request = new Request.Builder()
            .url(url)
            .post(body)
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body().string();
            JSONObject json = JSON.parseObject(responseBody);
            if (json.getInteger("code") == 0) {
                return json.getJSONObject("data").getString("chat_id");
            }
            return null;
        }
    }
    
    public String getMessage(String chatId) throws IOException {
        """获取聊天结果"""
        String url = appConfig.getKouziApiUrl() + "/chat/message?chat_id=" + chatId;
        
        Request request = new Request.Builder()
            .url(url)
            .get()
            .build();
        
        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body().string();
            JSONObject json = JSON.parseObject(responseBody);
            if (json.getInteger("code") == 0) {
                JSONArray messages = json.getJSONObject("data").getJSONArray("messages");
                // 找到助手的回复
                for (int i = messages.size() - 1; i >= 0; i--) {
                    JSONObject msg = messages.getJSONObject(i);
                    if ("assistant".equals(msg.getString("role"))) {
                        return msg.getString("content");
                    }
                }
            }
            return "抱歉，暂时无法回复，请稍后再试";
        }
    }
}