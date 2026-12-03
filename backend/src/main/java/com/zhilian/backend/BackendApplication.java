package com.zhilian.backend;

import io.github.cdimascio.dotenv.Dotenv;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Path;
import java.nio.file.Paths;

@SpringBootApplication
public class BackendApplication {

    private static final Logger logger = LoggerFactory.getLogger(BackendApplication.class);

    public static void main(String[] args) {
        // 加载 .env 文件
        try {
            // 获取当前工作目录，然后定位到 backend 目录
            Path currentDir = Paths.get("").toAbsolutePath();
            logger.info("当前工作目录: {}", currentDir);

            // 查找 backend 目录（可能在当前目录或父目录）
            Path backendPath = currentDir.resolve("backend");
            if (!backendPath.toFile().exists()) {
                backendPath = currentDir.getParent().resolve("backend");
            }
            logger.info("Backend 目录: {}", backendPath);

            // 在 backend 目录下查找 .env 文件
            Dotenv dotenv = Dotenv.configure()
                    .directory(backendPath.toString())
                    .filename(".env")
                    .ignoreIfMalformed()
                    .load();

            // 将 .env 中的变量设置到系统环境变量
            String apiKey = dotenv.get("DEEPSEEK_API_KEY");
            if (apiKey != null && !apiKey.isEmpty()) {
                System.setProperty("DEEPSEEK_API_KEY", apiKey);
                logger.info("已从 backend/.env 文件加载环境变量: DEEPSEEK_API_KEY");
            } else {
                logger.warn("DEEPSEEK_API_KEY 未在 .env 文件中配置");
            }
        } catch (Exception e) {
            logger.warn("未找到 .env 文件或加载失败: {}. DeepSeek API 功能可能不可用。", e.getMessage());
        }

        SpringApplication.run(BackendApplication.class, args);
    }
}
