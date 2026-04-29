import threading
import time
from wechatpy import parse_message
from wechatpy.replies import TextReply
from kouzi_client import KouZiClient
from wechat_customer_service import get_wechat_customer_service
from config import ASYNC_PROCESSING, POLLING_MAX_RETRIES, POLLING_INTERVAL


def async_process_chat(chat_id, from_user, to_user):
    """异步处理聊天并发送客服消息"""
    kouzi_client = KouZiClient()
    wechat_cs = get_wechat_customer_service()
    
    # 轮询等待结果
    for attempt in range(POLLING_MAX_RETRIES):
        try:
            reply_content = kouzi_client.get_message(chat_id)
            
            if reply_content is None:
                # 消息还在处理中，继续等待
                time.sleep(POLLING_INTERVAL)
                continue
            
            if reply_content != "抱歉，暂时无法回复，请稍后再试":
                # 成功获取到回复，发送客服消息
                wechat_cs.send_text_message(from_user, reply_content)
                return
            
            # 其他错误情况
            break
            
        except Exception as e:
            print(f"异步获取消息异常 (第{attempt + 1}次): {e}")
            time.sleep(POLLING_INTERVAL)
    
    # 超时或失败处理
    timeout_msg = "处理超时，请稍后再试"
    wechat_cs.send_text_message(from_user, timeout_msg)


class WeChatHandler:
    def __init__(self):
        self.kouzi_client = KouZiClient()
    
    def handle_message(self, xml):
        """处理微信消息"""
        msg = parse_message(xml)
        
        if msg.type == "text":
            # 使用用户的OpenID作为user_id
            user_id = msg.source
            message = msg.content
            
            if ASYNC_PROCESSING:
                # 异步处理模式
                return self._handle_message_async(msg, user_id, message)
            else:
                # 同步处理模式
                return self._handle_message_sync(msg, user_id, message)
        else:
            # 非文本消息，返回默认回复
            reply = TextReply(content="抱歉，目前只支持文本消息", message=msg)
            return reply.render()
    
    def _handle_message_sync(self, msg, user_id, message):
        """同步处理消息（未认证服务号使用）"""
        try:
            # 调用扣子服务发起聊天
            chat_id = self.kouzi_client.send_chat(user_id, message)
            if not chat_id:
                reply_content = "消息发送失败，请稍后再试"
            else:
                # 获取聊天结果
                reply_content = self.kouzi_client.get_message(chat_id)
                # 如果没有获取到回复（处理中），返回提示
                if reply_content is None:
                    reply_content = "正在思考中，请您稍候..."
                # 如果返回错误提示，保持原样
                elif reply_content == "抱歉，暂时无法回复，请稍后再试":
                    pass
                # 成功获取到回复，直接返回
                else:
                    pass
        except Exception as e:
            print(f"同步处理消息异常: {e}")
            reply_content = "服务暂时繁忙，请稍后再试"
        
        # 创建回复
        reply = TextReply(content=reply_content, message=msg)
        return reply.render()
    
    def _handle_message_async(self, msg, user_id, message):
        """异步处理消息（推荐）"""
        # 调用扣子服务发起聊天
        chat_id = self.kouzi_client.send_chat(user_id, message)
        
        if chat_id:
            # 启动异步线程处理
            thread = threading.Thread(
                target=async_process_chat,
                args=(chat_id, msg.source, msg.target)
            )
            thread.daemon = True
            thread.start()
            
            # 立即返回"正在处理中"
            reply = TextReply(content="正在思考中，请稍候...", message=msg)
            return reply.render()
        else:
            # 发送失败，返回错误提示
            reply = TextReply(content="抱歉，暂时无法回复，请稍后再试", message=msg)
            return reply.render()
