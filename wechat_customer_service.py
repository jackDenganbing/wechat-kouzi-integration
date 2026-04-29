import requests
import time
from config import APP_ID, APP_SECRET


class WeChatCustomerService:
    def __init__(self):
        self.access_token = None
        self.token_expires_at = 0

    def get_access_token(self):
        """获取微信公众号access_token"""
        if self.access_token and time.time() < self.token_expires_at - 60:
            return self.access_token
        
        url = "https://api.weixin.qq.com/cgi-bin/token"
        params = {
            "grant_type": "client_credential",
            "appid": APP_ID,
            "secret": APP_SECRET
        }
        
        try:
            response = requests.get(url, params=params, timeout=10)
            data = response.json()
            if "access_token" in data:
                self.access_token = data["access_token"]
                self.token_expires_at = time.time() + data["expires_in"]
                return self.access_token
            else:
                print(f"获取access_token失败: {data}")
                return None
        except Exception as e:
            print(f"获取access_token异常: {e}")
            return None

    def send_text_message(self, touser, content):
        """发送客服文本消息"""
        access_token = self.get_access_token()
        if not access_token:
            return False
        
        url = f"https://api.weixin.qq.com/cgi-bin/message/custom/send?access_token={access_token}"
        data = {
            "touser": touser,
            "msgtype": "text",
            "text": {
                "content": content
            }
        }
        
        try:
            response = requests.post(url, json=data, timeout=10)
            result = response.json()
            if result.get("errcode") == 0:
                print(f"客服消息发送成功: {touser}")
                return True
            else:
                print(f"客服消息发送失败: {result}")
                return False
        except Exception as e:
            print(f"发送客服消息异常: {e}")
            return False


# 单例模式
_wechat_customer_service = None

def get_wechat_customer_service():
    global _wechat_customer_service
    if _wechat_customer_service is None:
        _wechat_customer_service = WeChatCustomerService()
    return _wechat_customer_service
