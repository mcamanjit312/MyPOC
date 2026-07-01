// util/SchemaResolver.java
package com.sterling.agent.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SchemaResolver implements InitializingBean {
    
    private static final Logger log = LoggerFactory.getLogger(SchemaResolver.class);
    
    private final JdbcTemplate jdbcTemplate;
    private final String schemaName;
    private String resolvedSchema;
    
    public SchemaResolver(
            @Qualifier("sterlingJdbcTemplate") JdbcTemplate jdbcTemplate,
            @Value("${spring.datasource.sterling.schema:STERDB}") String schemaName) {
        this.jdbcTemplate = jdbcTemplate;
        this.schemaName = schemaName;
    }
    
    @Override
    public void afterPropertiesSet() throws Exception {
        try {
            // Try to set the schema
            jdbcTemplate.execute("SET SCHEMA = " + schemaName);
            resolvedSchema = schemaName;
            log.info("Schema set to: {}", resolvedSchema);
        } catch (Exception e) {
            log.warn("Could not set schema to '{}', will use table names with schema prefix", schemaName);
            resolvedSchema = schemaName;
        }
    }
    
    public String getSchemaName() {
        return resolvedSchema;
    }
    
    public String qualifyTableName(String tableName) {
        return resolvedSchema + "." + tableName;
    }
}