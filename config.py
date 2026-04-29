# 扣子服务配置
KOUZI_API_URL = "https://api.kouzi.com"  # 实际部署的扣子服务地址
BOT_ID = "7628066064546398208"            # 智能体ID

# 微信公众号配置
WECHAT_TOKEN = "your_wechat_token"        # 微信公众号token
APP_ID = "your_app_id"                    # 微信公众号APP ID
APP_SECRET = "your_app_secret"            # 微信公众号APP Secret

# 异步处理配置（未认证服务号请设为False）
ASYNC_PROCESSING = False                  # 是否启用异步处理（未认证服务号禁用）
POLLING_MAX_RETRIES = 10                  # 最大轮询次数
POLLING_INTERVAL = 2                      # 轮询间隔（秒）
REQUEST_TIMEOUT = 4                       # 请求超时时间（秒），需小于微信5秒限制