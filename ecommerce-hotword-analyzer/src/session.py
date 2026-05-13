import requests

url = "https://www.bg90.cc/user/action.html"
headers = {
    "referer":"https://www.bg90.cc/user/login.html",
    "user-agent":"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36"
}
data = {
    "action":"login",
    "username":"18035985897",
    "password":"123",
}
session = requests.Session()
# resp = session.post(url,headers=headers,data=data)
# print(session.headers.get("cookies"))

#查看书架
book_url = "https://www.bg90.cc/user/bookcase.html"
book_resp = session.get(book_url,headers=headers)
print(book_resp.request.headers.get("cookie"))
print(book_resp.text)