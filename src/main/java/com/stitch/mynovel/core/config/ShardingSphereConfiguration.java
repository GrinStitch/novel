package com.stitch.mynovel.core.config;

import lombok.SneakyThrows;
import org.apache.shardingsphere.driver.api.yaml.YamlShardingSphereDataSourceFactory;
import org.apache.shardingsphere.infra.url.core.ShardingSphereURL;
import org.apache.shardingsphere.infra.url.core.ShardingSphereURLLoadEngine;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

// E:\java_Project\myNovel\src\main\java\com\stitch\mynovel\core\config\ShardingSphereConfiguration.java
@Configuration
@ConditionalOnProperty(prefix = "spring.shardingsphere", name = "enabled", havingValue = "true")
public class ShardingSphereConfiguration {

    private static final String URL = "classpath:shardingsphere-jdbc.yml";

    @Bean
    @SneakyThrows
    public DataSource shardingSphereDataSource() {
        ShardingSphereURLLoadEngine engine =
                new ShardingSphereURLLoadEngine(ShardingSphereURL.parse(URL));
        return YamlShardingSphereDataSourceFactory.createDataSource(engine.loadContent());
    }
}
