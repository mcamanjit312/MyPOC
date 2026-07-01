// config/DatabaseConfig.java
package com.sterling.agent.config;

import com.zaxxer.hikari.HikariConfig;

import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
@ConditionalOnProperty(name = "database.enabled", havingValue = "true", matchIfMissing = false)
@EnableTransactionManagement
public class DatabaseConfig {
    
    private static final Logger log = LoggerFactory.getLogger(DatabaseConfig.class);
    
    @Value("${spring.datasource.sterling.jdbc-url}")
    private String jdbcUrl;
    
    @Value("${spring.datasource.sterling.username}")
    private String username;
    
    @Value("${spring.datasource.sterling.password}")
    private String password;
    
    @Value("${spring.datasource.sterling.driver-class-name}")
    private String driverClassName;
    
    @Value("${spring.datasource.sterling.schema:STERDB}")
    private String schema;  // Default schema name
    
    @Value("${spring.datasource.sterling.hikari.maximum-pool-size:10}")
    private int maximumPoolSize;
    
    @Value("${spring.datasource.sterling.hikari.minimum-idle:2}")
    private int minimumIdle;
    
    @Value("${spring.datasource.sterling.hikari.connection-timeout:30000}")
    private long connectionTimeout;
    
    @Value("${spring.datasource.sterling.hikari.idle-timeout:600000}")
    private long idleTimeout;
    
    @Value("${spring.datasource.sterling.hikari.max-lifetime:1800000}")
    private long maxLifetime;
    
    @Value("${spring.datasource.sterling.hikari.connection-test-query:SELECT 1 FROM SYSIBM.SYSDUMMY1}")
    private String connectionTestQuery;
    
    @Bean(name = "sterlingDataSource")
    @Primary
    public DataSource sterlingDataSource() {
        log.info("Initializing Sterling OMS DataSource");
        log.info("Database URL: {}", jdbcUrl);
        log.info("Username: {}", username);
        log.info("Driver: {}", driverClassName);
        log.info("Default Schema: {}", schema);
        
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password);
        config.setDriverClassName(driverClassName);
        config.setMaximumPoolSize(maximumPoolSize);
        config.setMinimumIdle(minimumIdle);
        config.setConnectionTimeout(connectionTimeout);
        config.setIdleTimeout(idleTimeout);
        config.setMaxLifetime(maxLifetime);
        config.setConnectionTestQuery(connectionTestQuery);
        config.setPoolName("SterlingHikariPool");
        
        // Set default schema for DB2
        Properties dataSourceProperties = new Properties();
        dataSourceProperties.setProperty("currentSchema", schema);
        dataSourceProperties.setProperty("useSSL", "false");
        dataSourceProperties.setProperty("allowPublicKeyRetrieval", "true");
        
        // For DB2, also try these properties
        dataSourceProperties.setProperty("schema", schema);
        dataSourceProperties.setProperty("defaultSchema", schema);
        
        config.setDataSourceProperties(dataSourceProperties);
        
        HikariDataSource dataSource = new HikariDataSource(config);
        
        // Set default schema after connection pool is created
        try (var conn = dataSource.getConnection()) {
            conn.createStatement().execute("SET SCHEMA = " + schema);
            log.info("Default schema set to: {}", schema);
        } catch (Exception e) {
            log.warn("Could not set default schema: {}", e.getMessage());
        }
        
        log.info("Sterling OMS DataSource initialized successfully");
        
        return dataSource;
    }
    
    @Bean(name = "sterlingJdbcTemplate")
    @Primary
    public JdbcTemplate sterlingJdbcTemplate(
            @Qualifier("sterlingDataSource") DataSource dataSource) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        // Set schema for JdbcTemplate as well
        try {
            jdbcTemplate.execute("SET SCHEMA = " + schema);
        } catch (Exception e) {
            log.warn("Could not set schema for JdbcTemplate: {}", e.getMessage());
        }
        return jdbcTemplate;
    }
    
    @Bean(name = "sterlingTransactionManager")
    @Primary
    public PlatformTransactionManager sterlingTransactionManager(
            @Qualifier("sterlingDataSource") DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}