# 电商热词与商品关联分析系统 - 毕业设计

## 项目简介

基于KMeans聚类算法的电商热词与商品关联分析系统。通过Python爬虫采集电商数据，使用KMeans算法进行热词聚类分析，Vue3前端展示分析结果。支持Docker容器化部署。

## 技术栈

Spring Boot, Vue 3, TypeScript, Python, KMeans, Docker, ECharts, Element Plus, MyBatis, MySQL, Web Crawler

## 功能列表

- 电商数据爬虫采集（京东、百度、豆瓣）
- KMeans聚类算法热词分析
- 商品与热词关联分析
- ECharts可视化数据大屏
- RESTful API接口设计
- Docker容器化部署支持
- Vue3 + TypeScript现代化前端
- 热词模板与商品模板管理

## 运行说明

1. 导入create_tables.sql到MySQL
2. 启动SpringBoot后端
3. cd HotWordInsight-Vue && npm install && npm run dev
4. 运行Python爬虫采集数据
5. 触发KMeans聚类分析
6. 访问前端查看分析结果
7. 或使用Docker Compose一键部署

## 项目结构

```
├── src/            # 源代码目录
├── web/            # Web资源（如适用）
├── sql/            # 数据库SQL脚本
├── pom.xml         # Maven配置（如适用）
└── README.md       # 项目说明
```

## 作者

- 张宸鸣 (MrZhang3650)
- 重庆财经学院 软件工程专业 2026届

## 许可

本项目仅用于学习交流目的。
