import requests

url = "https://movie.douban.com/j/chart/top_list?type=24&interval_id=100%3A90&action=&start=0&limit=20"

headers = {
    "user-agent":"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36",
    "referer":"https://movie.douban.com/typerank?type_name=%E5%96%9C%E5%89%A7&type=24&interval_id=100:90&action=",
}

resp = requests.get(url,headers=headers)
movie_data = resp.json()
# print(movie_data)
for movie in movie_data:
    title = movie["title"]
    score = movie["score"]
    #f 是 format 的缩写；写在字符串开头引号前（如 f"..." 或 f'''...'''）；允许你在字符串中直接嵌入变量或表达式，用 {} 包裹。
    print(f"电影名：{title}-评分：{score}")
    # print("电影名："+title+"-评分："+score)