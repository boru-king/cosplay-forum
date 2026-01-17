FROM openjdk:17-jdk-slim

WORKDIR /app

# 复制Maven构建的jar文件
COPY target/cos-forum-1.0.0.jar app.jar

# 创建uploads目录
RUN mkdir -p /app/uploads

# 暴露端口
EXPOSE 8080

# 启动应用
ENTRYPOINT ["java", "-jar", "app.jar"]
