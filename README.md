# 超市管理系统

这是一个基于Spring Boot和Vue.js的超市管理系统，支持商品管理、订单管理、员工管理、库存分析等功能。

## 项目结构

```
demo/
├── src/main/java/com/example/demo/     # 后端源码
│   ├── controller/                     # 控制器
│   ├── service/                        # 服务层
│   ├── entity/                         # 实体类
│   ├── repository/                     # 数据访问层
│   └── config/                         # 配置类
├── frontend/                          # 前端源码
│   ├── src/                           # Vue.js 源码
│   ├── public/                        # 静态资源
│   └── package.json                   # 前端依赖
└── pom.xml                            # Maven 配置
```

## 部署方式

### 方式一：独立部署（推荐用于开发）

1. **启动后端服务**

```bash
# 在项目根目录执行
mvn spring-boot:run
```

后端服务将运行在 `http://localhost:8081`

2. **启动前端服务**

```bash
# 在 frontend 目录执行
cd frontend
npm install
npm run dev
```

前端开发服务器将运行在 `http://localhost:5173`

### 方式二：一体化部署（推荐用于生产）

使用我们提供的构建脚本：

```bash
# Windows
build.bat

# 或者手动执行以下步骤：
# 1. 构建前端
cd frontend
npm install
npm run build

# 2. 将前端构建结果复制到后端
xcopy dist ..\src\main\resources\static /E /I /Y  # Windows

# 3. 构建后端
cd ..
mvn clean package -DskipTests

# 4. 运行应用
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

应用将运行在 `http://localhost:8081`

## 部署到远程服务器

要让别人可以通过URL访问您的应用，您需要：

1. **部署到云服务器**：
   - 租用云服务器（如阿里云、腾讯云、AWS等）
   - 将构建好的JAR文件上传到服务器
   - 在服务器上运行应用：`java -jar demo-0.0.1-SNAPSHOT.jar`
   - 配置防火墙开放相应端口

2. **使用容器部署**：
   创建 Dockerfile：
   ```dockerfile
   FROM openjdk:17-jdk-slim
   
   WORKDIR /app
   
   COPY target/demo-0.0.1-SNAPSHOT.jar app.jar
   
   EXPOSE 8081
   
   ENTRYPOINT ["java", "-jar", "app.jar"]
   ```
   
   构建并运行：
   ```bash
   docker build -t supermarket-app .
   docker run -p 8081:8081 supermarket-app
   ```

3. **使用PaaS平台**：
   - 部署到 Heroku、Azure、Google Cloud 等平台
   - 配置自动构建和部署

## 环境配置

### 后端配置

在 `src/main/resources/application.properties` 中配置：

```properties
# 服务器端口
server.port=8081

# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3307/product_management?useSSL=false&serverTimezone=UTC&characterEncoding=utf8
spring.datasource.username=root
spring.datasource.password=000000

# JWT配置
jwt.secret=your-secret-key
jwt.expiration=86400
```

### 前端配置

在 `frontend/.env.production` 中配置：

```bash
# 生产环境API地址
VITE_API_BASE_URL=/api
```

## 访问应用

**重要说明**：Web应用程序必须运行在服务器上才能通过URL访问，这是Web技术的基本原理。

- 本地访问：构建并运行应用后，访问 `http://localhost:8081`
- 局域网访问：在运行应用的机器上，访问 `http://本机IP:8081`
- 互联网访问：需要将应用部署到公网可访问的服务器，访问 `http://服务器IP:8081` 或 `http://域名:8081`

如果要让其他人无需在您本地启动服务就能访问，您必须：
1. 将应用部署到公共服务器
2. 确保服务器持续运行
3. 提供服务器的IP地址或域名给他人访问

## 技术栈

- **后端**: Spring Boot, Spring Security, JWT, MySQL
- **前端**: Vue 3, TypeScript, Axios, Vite
- **数据库**: MySQL
- **构建工具**: Maven, npm