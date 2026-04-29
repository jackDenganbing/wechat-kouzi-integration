package com.example.wechat.util;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Map;

public class XmlUtil {
    public static Map<String, String> parseXml(String xml) {
        """解析XML"""
        Map<String, String> map = new HashMap<>();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new ByteArrayInputStream(xml.getBytes("UTF-8")));
            Element root = document.getDocumentElement();
            NodeList nodeList = root.getChildNodes();
            
            for (int i = 0; i < nodeList.getLength(); i++) {
                if (nodeList.item(i) instanceof Element) {
                    Element element = (Element) nodeList.item(i);
                    map.put(element.getNodeName(), element.getTextContent());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }
    
    public static String createTextReply(String toUser, String fromUser, String content) {
        """创建文本回复"""
        long createTime = System.currentTimeMillis() / 1000;
        return String.format(
            "<xml>\n" +
            "  <ToUserName><![CDATA[%s]]></ToUserName>\n" +
            "  <FromUserName><![CDATA[%s]]></FromUserName>\n" +
            "  <CreateTime>%d</CreateTime>\n" +
            "  <MsgType><![CDATA[text]]></MsgType>\n" +
            "  <Content><![CDATA[%s]]></Content>\n" +
            "</xml>",
            toUser, fromUser, createTime, content
        );
    }
}