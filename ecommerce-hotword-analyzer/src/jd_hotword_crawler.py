# src/jd_hotword_crawler.py
# 京东搜索下拉热词爬虫模块
# 功能：读取商品类目列表，调用京东公开接口获取搜索建议（热词），并保存为 CSV 文件
# 作者：MrZhang
# 日期：2025年12月15日

import requests  # 用于发送 HTTP 网络请求
import pandas as pd  # 用于数据整理与 CSV 导出
import time  # 用于添加请求间隔，避免触发反爬
from datetime import datetime  # 用于生成时间戳
from pathlib import Path  # 用于跨平台路径操作（兼容 Windows/macOS/Linux）


class JDHotWordCrawler:
    """
    京东热词爬虫类
    封装了会话管理、热词抓取、类目加载、结果保存等核心功能
    """

    def __init__(self):
        """初始化爬虫会话和请求头"""
        # 创建一个持久会话，复用 TCP 连接，提升效率
        self.session = requests.Session()

        # 设置请求头，模拟真实浏览器访问，降低被反爬风险
        self.session.headers.update({
            "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
            "Referer": "https://search.jd.com/",  # 表示请求来自京东搜索页
            "Accept": "application/json, text/plain, */*"  # 接受 JSON 响应
        })

        # 京东搜索建议接口（公开 Ajax 接口，无需登录）
        self.base_url = "https://search-x.jd.com/Ajax/SearchAuto"

    def fetch_hotwords(self, keyword: str, limit: int = 15) -> list:
        """
        根据关键词从京东获取搜索下拉热词

        :param keyword: 商品类目关键词，如 "防晒霜"
        :param limit: 最多返回多少条热词，默认 15 条
        :return: 热词列表，如 ["防晒霜 安耐晒", "防晒霜 小金瓶", ...]
        """
        # 构造请求参数
        params = {"v": "1", "key": keyword}

        try:
            # 发送 GET 请求，设置超时时间为 10 秒
            resp = self.session.get(self.base_url, params=params, timeout=10)

            # 如果响应状态码为 200（成功）
            if resp.status_code == 200:
                # 解析 JSON 响应
                data = resp.json()
                words = []
                # 遍历返回的热词结果（最多取 limit 条）
                for item in data.get("result", [])[:limit]:
                    word = item.get("word", "").strip()  # 提取热词并去除首尾空格
                    # 过滤掉空字符串或长度小于 2 的无效词
                    if word and len(word) >= 2:
                        words.append(word)
                return words
            else:
                # 打印 HTTP 错误状态码（如 403、500 等）
                print(f"⚠️ HTTP {resp.status_code} for keyword: {keyword}")
                return []
        except Exception as e:
            # 捕获网络异常、JSON 解析错误等，并打印错误信息
            print(f"❌ 抓取失败 [{keyword}]: {e}")
            return []

    def load_categories(self, file_path: str = "data/categories.txt") -> list:
        """
        从本地文件加载商品类目列表

        :param file_path: 类目文件路径，默认为 data/categories.txt
        :return: 类目关键词列表，如 ["防晒霜", "蓝牙耳机", ...]
        """
        path = Path(file_path)
        # 检查文件是否存在
        if not path.exists():
            print(f"❌ 类目文件未找到: {file_path}")
            return []

        # 以 UTF-8 编码读取文件，兼容中文
        with open(path, "r", encoding="utf-8") as f:
            categories = []
            for line in f:
                stripped = line.strip()  # 去除换行符和空格
                if stripped:  # 忽略空行
                    categories.append(stripped)
        return categories

    def run(self):
        """主运行方法：协调整个爬取流程"""
        # 加载用户指定的商品类目
        categories = self.load_categories()
        if not categories:
            print("❗ 请先在 data/categories.txt 中填写商品类目（每行一个）")
            return

        all_records = []  # 存储所有采集到的热词记录
        timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S")  # 当前时间戳
        print(f"🔍 开始采集京东热词（共 {len(categories)} 个类目）...")

        # 遍历每个类目，逐个抓取热词
        for cat in categories:
            print(f"  → 正在抓取 [{cat}] ...")
            hotwords = self.fetch_hotwords(cat, limit=15)

            # 为每条热词生成结构化记录（含排名、来源等）
            for rank, word in enumerate(hotwords, start=1):
                all_records.append({
                    "timestamp": timestamp,  # 采集时间
                    "category": cat,  # 所属类目
                    "hotword": word,  # 热词内容
                    "rank": rank,  # 在下拉列表中的排名
                    "source": "jd"  # 数据来源平台
                })

            # 每次请求后暂停 1.5 秒，模拟人工操作，避免被限流
            time.sleep(1.5)

        # 如果成功采集到数据，则保存为 CSV 文件
        if all_records:
            # 生成带日期的文件名，如 jd_hotwords_20251215.csv
            date_str = datetime.now().strftime("%Y%m%d")
            output_dir = Path("output")
            output_dir.mkdir(exist_ok=True)  # 自动创建 output 目录（如果不存在）
            output_file = output_dir / f"jd_hotwords_{date_str}.csv"

            # 使用 pandas 将数据转为 DataFrame 并导出
            df = pd.DataFrame(all_records)
            # 使用 utf-8-sig 编码，确保 Excel 能正确显示中文（避免乱码）
            df.to_csv(output_file, index=False, encoding="utf-8-sig")

            print(f"\n✅ 成功采集 {len(all_records)} 条热词！")
            print(f"📁 已保存至: {output_file.absolute()}")
        else:
            print("❌ 未采集到任何有效热词，请检查网络或类目关键词。")


# 程序入口：当直接运行本脚本时执行
if __name__ == "__main__":
    crawler = JDHotWordCrawler()
    crawler.run()