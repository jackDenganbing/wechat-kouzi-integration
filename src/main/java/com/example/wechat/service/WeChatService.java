package com.example.wechat.service;

import com.example.wechat.util.XmlUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.wechat.config.AppConfig;

import java.util.Map;

@Service
public class WeChatService {
    private final KouZiService kouZiService;
    private final AppConfig appConfig;
    
    @Autowired
    public WeChatService(KouZiService kouZiService, AppConfig appConfig) {
        this.kouZiService = kouZiService;
        this.appConfig = appConfig;
    }
    
    public String handleMessage(String xml) {
        """处理微信消息"""
        Map<String, String> msgMap = XmlUtil.parseXml(xml);
        String msgType = msgMap.get("MsgType");
        
        if ("text".equals(msgType)) {
            // 使用用户的OpenID作为user_id
            String userId = msgMap.get("FromUserName");
            String message = msgMap.get("Content");
            
            try {
                // 调用扣子服务
                String chatId = kouZiService.sendChat(userId, message);
                String replyContent;
                if (chatId != null) {
                    replyContent = kouZiService.getMessage(chatId);
                } else {
                    replyContent = "抱歉，暂时无法回复，请稍后再试";
                }
                
                // 创建回复
                return XmlUtil.createTextReply(
                    msgMap.get("FromUserName"),
                    msgMap.get("ToUserName"),
                    replyContent
                );
            } catch (Exception e) {
                e.printStackTrace();
                return XmlUtil.createTextReply(
                    msgMap.get("FromUserName"),
                    msgMap.get("ToUserName"),
                    "抱歉，暂时无法回复，请稍后再试"
                );
            }
        } else {
            // 非文本消息，返回默认回复
            return XmlUtil.createTextReply(
                msgMap.get("FromUserName"),
                msgMap.get("ToUserName"),
                "抱歉，目前只支持文本消息"
            );
        }
    }
}