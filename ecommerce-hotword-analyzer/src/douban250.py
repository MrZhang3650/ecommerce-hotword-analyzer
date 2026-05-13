import requests
url = "https://movie.douban.com/top250"

headers = {
    'user-agent':'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36'
}
resp = requests.get(url,headers=headers)
data = resp.text
with open("douban250.html","w",encoding="utf-8") as f:
    f.write(data)