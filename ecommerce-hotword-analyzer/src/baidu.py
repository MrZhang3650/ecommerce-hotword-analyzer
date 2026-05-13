import time
# from os import times

# import requests
# import fake_useragent

# url = "https://www.baidu.com/s"
#随机用户代理
# uat = fake_useragent.UserAgent()
# ua = uat.random
# print(ua)
#头部
# headers = {
    # "user-agent":ua
# }
#负载
# params = {
#     "ie":"utf-8",
#     "f":"8",
#     "rsv_bp":"1",
#     "rsv_idx":"1",
#     "tn":"baidu",
#     "wd":"helloworld",
#     "fenlei":"256",
#     "oq":"helloword",
#     "rsv_pq":"dbf710670065808c",
#     "rsv_t":"6aa7DGzacOFkW5GX31eQUsy6OCZWGpz6Th//drr6rp7Qls212Y1PBkPz2j8",
#     "rqlang":"cn",
#     "rsv_enter":"1",
#     "rsv_dl":"tb",
#     "rsv_btype":"t",
#     "inputT":"7602",
#     "rsv_sug3":"2",
#     "rsv_sug1":"2",
#     "rsv_sug7":"100",
#     "prefixsug":"helloword",
#     "rsp":"3",
#     "rsv_sug4":"7602",
# }
#IP代理
# proxies={
#     "http":"http://127.0.0.1",
#     "https":"https://127.0.0.1",
# }
#取消重定向
# allow_redirects=False
#SSL证书错误，False不验证证书
# verify=False
#GET方式
# resp = requests.get(url,headers=headers,params=params,timeout=3)
#post方式
# resp1 = requests.post(url,headers=headers,params=params)
# print(resp.status_code)
# data = resp.text
# with open("baidu1.html","w",encoding="utf-8") as f:
#     f.write(data)

from retrying import retry

num = 1
#装饰器，最大尝试次数=3
@retry(stop_max_attempt_number=3)
def test():
    global num
    print("num=",num)
    num += 1
    time.sleep(1)
    for i in 100:
        print("i",i)

if __name__ == "__main__":
    # 这里的代码只在“直接运行本文件”时执行
    try:
        test()
    except Exception as ret:
        print("产生异常")
        print(ret)
    else:
        print("没有异常")