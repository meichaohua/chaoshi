# 项目部署指南

## 构建前端应用

1. 进入前端目录：
```bash
cd frontend
```

2. 安装依赖：
```bash
npm install
```

3. 构建生产版本：
```bash
npm run build
```

这将在 `dist` 目录生成前端静态文件。

## 部署前后端应用

### 方案一：独立部署（推荐）

#### 1. 部署后端
- 打包后端应用：
```bash
mvn clean package -DskipTests
```

- 运行后端应用：
```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

后端默认运行在 http://localhost:8081

#### 2. 部署前端
- 修改前端 `.env.production` 文件中的API地址：
```
VITE_API_BASE_URL=http://your-domain.com:8081/api
```

- 构建前端：
```bash
npm run build
```

- 将 `dist` 目录下的文件部署到静态服务器（如Nginx）：
  - 配置Nginx将非API请求转发到前端静态文件
  - 将 `/api/` 开头的请求代理到后端服务

### 方案二：集成部署

将前端构建产物集成到后端：

1. 构建前端：
```bash
cd frontend && npm run build
```

2. 将 `frontend/dist` 目录下的内容复制到 `src/main/resources/static` 目录

3. 打包后端：
```bash
mvn clean package -DskipTests
```

4. 运行打包好的JAR文件：
```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

## 环境变量配置

### 前端环境变量

- `VITE_API_BASE_URL`: API基础URL，例如：
  - 开发环境：`http://localhost:8081/api`
  - 生产环境：`https://your-domain.com/api` 或 `/api`（如果前后端同域）

### 后端环境变量

在 `application.properties` 中可配置：

```
# 服务器端口
server.port=8081

# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3307/product_management?useSSL=false&serverTimezone=UTC&characterEncoding=utf8
spring.datasource.username=root
spring.datasource.password=000000
```

## Nginx配置示例

如果使用Nginx作为反向代理：

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端静态资源
    location / {
        root /path/to/frontend/dist;
        try_files $uri $uri/ /index.html;
    }

    # API请求代理到后端
    location /api/ {
        proxy_pass http://localhost:8081/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```