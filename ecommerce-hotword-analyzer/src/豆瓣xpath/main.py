import requests
from lxml import etree

url = "https://movie.douban.com/top250"
headers = {
    "user-agent":"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36",
    "referer":"https://cn.bing.com/",
}
resp = requests.get(url,headers=headers)
html = resp.text
with open("douban.html","w",encoding="utf-8") as f:
    f.write(html)

tree = etree.HTML(html)
#//*[@id="content"]/div/div[1]/ol/li[1]/div/div[2]/div[1]/a/span[1]
li_list = tree.xpath('//div[@id="content"]/div/div/ol/li')
for li in li_list:
    title = li.xpath('/div/div[2]/div[1]/a/span[1]/text()')[0]
    score = li.xpath('/div/div[2]/div[2]/div/span[2]/text()')[0]
    print(f"电影名：{title}-评分：{score}")