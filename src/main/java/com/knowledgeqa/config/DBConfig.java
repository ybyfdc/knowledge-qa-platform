package com.knowledgeqa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DBConfig {
    private static final Properties properties = new Properties();
    
    static {
        try (InputStream input = DBConfig.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new RuntimeException("db.properties not found in classpath");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load db.properties", e);
        }
    }
    
    // ========== MySQL 驱动 ==========
    public static String getMysqlDriver() {
        return properties.getProperty("mysql.driver");
    }
    
    // ========== MySQL 主库配置（写） ==========
    public static String getMysqlMasterUrl() {
        return properties.getProperty("mysql.master.url");
    }
    
    public static String getMysqlMasterUsername() {
        return properties.getProperty("mysql.master.username", "root");
    }
    
    public static String getMysqlMasterPassword() {
        return properties.getProperty("mysql.master.password");
    }
    
    // ========== MySQL 从库配置（读） ==========
    public static String getMysqlSlaveUrl() {
        return properties.getProperty("mysql.slave.url");
    }
    
    public static String getMysqlSlaveUsername() {
        return properties.getProperty("mysql.slave.username", "root");
    }
    
    public static String getMysqlSlavePassword() {
        return properties.getProperty("mysql.slave.password");
    }
    
    // ========== 连接池通用配置 ==========
    public static int getMysqlMaxPoolSize() {
        return Integer.parseInt(properties.getProperty("mysql.maximumPoolSize", "10"));
    }
    
    public static int getMysqlMinIdle() {
        return Integer.parseInt(properties.getProperty("mysql.minimumIdle", "5"));
    }
    
    public static int getMysqlConnectionTimeout() {
        return Integer.parseInt(properties.getProperty("mysql.connectionTimeout", "30000"));
    }
    
    // ========== MongoDB配置 ==========
    public static String getMongoHost() {
        return properties.getProperty("mongo.host", "localhost");
    }
    
    public static int getMongoPort() {
        return Integer.parseInt(properties.getProperty("mongo.port", "27017"));
    }
    
    public static String getMongoDatabase() {
        return properties.getProperty("mongo.database", "knowledge_qa");
    }
}