package com.knowledgeqa.util;

import com.knowledgeqa.config.DBConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

public class MySQLDBUtil {
    private static final Logger logger = LoggerFactory.getLogger(MySQLDBUtil.class);
    
    // 主库数据源（写）
    private static HikariDataSource masterDataSource;
    // 从库数据源（读）
    private static HikariDataSource slaveDataSource;
    
    static {
        try {
            Class.forName(DBConfig.getMysqlDriver());
            
            // ========== 初始化主库（写） ==========
            HikariConfig masterConfig = new HikariConfig();
            masterConfig.setJdbcUrl(DBConfig.getMysqlMasterUrl());
            masterConfig.setUsername(DBConfig.getMysqlMasterUsername());
            masterConfig.setPassword(DBConfig.getMysqlMasterPassword());
            masterConfig.setMaximumPoolSize(DBConfig.getMysqlMaxPoolSize());
            masterConfig.setMinimumIdle(DBConfig.getMysqlMinIdle());
            masterConfig.setConnectionTimeout(DBConfig.getMysqlConnectionTimeout());
            masterConfig.setPoolName("MasterPool");
            masterDataSource = new HikariDataSource(masterConfig);
            logger.info("MySQL主库连接池初始化成功");
            
            // ========== 初始化从库（读） ==========
            HikariConfig slaveConfig = new HikariConfig();
            slaveConfig.setJdbcUrl(DBConfig.getMysqlSlaveUrl());
            slaveConfig.setUsername(DBConfig.getMysqlSlaveUsername());
            slaveConfig.setPassword(DBConfig.getMysqlSlavePassword());
            slaveConfig.setMaximumPoolSize(DBConfig.getMysqlMaxPoolSize() * 2);
            slaveConfig.setMinimumIdle(DBConfig.getMysqlMinIdle());
            slaveConfig.setConnectionTimeout(DBConfig.getMysqlConnectionTimeout());
            slaveConfig.setPoolName("SlavePool");
            slaveDataSource = new HikariDataSource(slaveConfig);
            logger.info("MySQL从库连接池初始化成功");
            
        } catch (Exception e) {
            logger.error("MySQL连接池初始化失败", e);
            throw new RuntimeException("MySQL连接池初始化失败", e);
        }
    }
    
    /**
     * 获取主库连接（用于写操作：INSERT, UPDATE, DELETE）
     */
    public static Connection getMasterConnection() throws SQLException {
        return masterDataSource.getConnection();
    }
    
    /**
     * 获取从库连接（用于读操作：SELECT）
     */
    public static Connection getSlaveConnection() throws SQLException {
        return slaveDataSource.getConnection();
    }
    
    /**
     * 根据操作类型自动选择数据源
     * 写操作 → 主库，读操作 → 从库
     */
    public static Connection getConnection(boolean isWrite) throws SQLException {
        if (isWrite) {
            return getMasterConnection();
        } else {
            return getSlaveConnection();
        }
    }
    
    /**
     * 获取主库数据源（用于连接池监控）
     */
    public static HikariDataSource getMasterDataSource() {
        return masterDataSource;
    }
    
    public static void close() {
        if (masterDataSource != null && !masterDataSource.isClosed()) {
            masterDataSource.close();
        }
        if (slaveDataSource != null && !slaveDataSource.isClosed()) {
            slaveDataSource.close();
        }
        logger.info("MySQL连接池已关闭");
    }
}