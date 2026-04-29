from flask import Flask, request
from wechatpy.utils import check_signature
from wechatpy.exceptions import InvalidSignatureException
from wechat_handler import WeChatHandler
from config import WECHAT_TOKEN

app = Flask(__name__)
wechat_handler = WeChatHandler()


@app.route("/wechat", methods=["GET", "POST"])
def wechat():
    """微信公众号消息处理"""
    # GET请求用于验证服务器配置
    if request.method == "GET":
        signature = request.args.get("signature", "")
        timestamp = request.args.get("timestamp", "")
        nonce = request.args.get("nonce", "")
        echostr = request.args.get("echostr", "")
        
        try:
            check_signature(WECHAT_TOKEN, signature, timestamp, nonce)
            return echostr
        except InvalidSignatureException:
            return "Invalid signature", 403
    
    # POST请求用于处理消息
    else:
        xml = request.data
        return wechat_handler.handle_message(xml)


@app.route("/health")
def health():
    """健康检查接口"""
    return "OK"


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=80)
