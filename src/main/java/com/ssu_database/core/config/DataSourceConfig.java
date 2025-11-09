package com.ssu_database.core.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;

@Slf4j
@Configuration
public class DataSourceConfig {

    private final DataSource dataSource;
    private final DataSourceProperties dataSourceProperties;

    @Value("${spring.datasource.url:}")
    private String datasourceUrl;

    @Value("${spring.datasource.username:}")
    private String datasourceUsername;

    @Value("${spring.datasource.driver-class-name:}")
    private String driverClassName;

    @Value("${SPRING_DATASOURCE_URL:}")
    private String envDatasourceUrl;

    @Value("${SPRING_DATASOURCE_PORT:}")
    private String envDatasourcePort;

    @Value("${SPRING_DATASOURCE_USERNAME:}")
    private String envDatasourceUsername;

    @Value("${spring.profiles.active:}")
    private String activeProfile;

    public DataSourceConfig(DataSource dataSource, DataSourceProperties dataSourceProperties) {
        this.dataSource = dataSource;
        this.dataSourceProperties = dataSourceProperties;
    }

    @PostConstruct
    public void logDataSourceInfo() {
        log.info("========== Database Connection Configuration ==========");
        log.info("Active Profile: {}", activeProfile);
        log.info("Environment Variables:");
        log.info("  SPRING_DATASOURCE_URL: {}", maskSensitiveInfo(envDatasourceUrl));
        log.info("  SPRING_DATASOURCE_PORT: {}", envDatasourcePort);
        log.info("  SPRING_DATASOURCE_USERNAME: {}", envDatasourceUsername);
        log.info("  SPRING_DATASOURCE_PASSWORD: [MASKED]");
        log.info("Spring Boot Configuration:");
        log.info("  spring.datasource.url: {}", maskSensitiveInfo(datasourceUrl));
        log.info("  spring.datasource.username: {}", datasourceUsername);
        log.info("  spring.datasource.driver-class-name: {}", driverClassName);
        log.info("DataSourceProperties:");
        log.info("  URL: {}", maskSensitiveInfo(dataSourceProperties.getUrl()));
        log.info("  Username: {}", dataSourceProperties.getUsername());
        log.info("  Driver Class Name: {}", dataSourceProperties.getDriverClassName());

        try {
            Connection connection = dataSource.getConnection();
            DatabaseMetaData metaData = connection.getMetaData();
            log.info("Database Connection Info:");
            log.info("  Database Product Name: {}", metaData.getDatabaseProductName());
            log.info("  Database Product Version: {}", metaData.getDatabaseProductVersion());
            log.info("  Driver Name: {}", metaData.getDriverName());
            log.info("  Driver Version: {}", metaData.getDriverVersion());
            log.info("  JDBC URL: {}", maskSensitiveInfo(metaData.getURL()));
            log.info("  Username: {}", metaData.getUserName());
            connection.close();
        } catch (Exception e) {
            log.error("Failed to get database connection info: {}", e.getMessage(), e);
        }
        log.info("======================================================");
    }

    private String maskSensitiveInfo(String url) {
        if (url == null || url.isEmpty()) {
            return "[NOT SET]";
        }
        // JDBC URL에서 비밀번호 부분을 마스킹
        // jdbc:mysql://host:port/db?password=xxx 형태를 마스킹
        if (url.contains("password=")) {
            return url.replaceAll("password=[^&;]+", "password=***");
        }
        return url;
    }
}

