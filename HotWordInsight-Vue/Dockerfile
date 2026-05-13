# 构建阶段：VITE_APP_API_URL 在构建时写入前端，请按实际后端地址传入
FROM node:22-bookworm-slim AS builder
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY . .

ARG VITE_APP_API_URL=http://127.0.0.1:8080/hotwordinsight
ARG VITE_APP_TITLE=HotWordInsight
ENV VITE_APP_API_URL=$VITE_APP_API_URL
ENV VITE_APP_TITLE=$VITE_APP_TITLE

RUN npm run build

FROM nginx:1.27-alpine
COPY deploy/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /app/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
