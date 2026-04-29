import requests
from config import KOUZI_API_URL, BOT_ID, REQUEST_TIMEOUT


class KouZiClient:
    def __init__(self):
        self.api_url = KOUZI_API_URL
        self.bot_id = BOT_ID
        self.timeout = REQUEST_TIMEOUT
    
    def send_chat(self, user_id, message):
        """发送聊天消息"""
        url = f"{self.api_url}/chat"
        payload = {
            "bot_id": self.bot_id,
            "user_id": user_id,
            "stream": False,
            "auto_save_history": True,
            "additional_messages": [
                {
                    "role": "user",
                    "content": message,
                    "content_type": "text"
                }
            ]
        }
        
        try:
            response = requests.post(url, json=payload, timeout=self.timeout)
            data = response.json()
            if data.get("code") == 0:
                return data.get("data", {}).get("chat_id")
            else:
                print(f"扣子服务send_chat失败: {data}")
        except requests.exceptions.Timeout:
            print(f"扣子服务send_chat超时 (超过{self.timeout}秒)")
        except requests.exceptions.RequestException as e:
            print(f"扣子服务send_chat请求异常: {e}")
        except Exception as e:
            print(f"扣子服务send_chat异常: {e}")
        
        return None
    
    def get_message(self, chat_id):
        """获取聊天结果"""
        url = f"{self.api_url}/chat/message"
        params = {"chat_id": chat_id}
        
        try:
            response = requests.get(url, params=params, timeout=self.timeout)
            data = response.json()
            if data.get("code") == 0:
                messages = data.get("data", {}).get("messages", [])
                # 找到助手的回复
                for msg in reversed(messages):
                    if msg.get("role") == "assistant":
                        return msg.get("content")
                # 没有找到助手回复，说明可能还在处理中
                return None
            else:
                print(f"扣子服务get_message失败: {data}")
        except requests.exceptions.Timeout:
            print(f"扣子服务get_message超时 (超过{self.timeout}秒)")
        except requests.exceptions.RequestException as e:
            print(f"扣子服务get_message请求异常: {e}")
        except Exception as e:
            print(f"扣子服务get_message异常: {e}")
        
        return "抱歉，暂时无法回复，请稍后再试"
