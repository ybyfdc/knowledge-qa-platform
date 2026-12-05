package com.knowledgeqa.util;

import com.knowledgeqa.config.DBConfig;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MongoDBUtil {
    private static final Logger logger = LoggerFactory.getLogger(MongoDBUtil.class);
    private static MongoClient mongoClient;
    private static MongoDatabase database;
    
    static {
        try {
            String host = DBConfig.getMongoHost();
            int port = DBConfig.getMongoPort();
            String connectionString = String.format("mongodb://%s:%d", host, port);
            
            mongoClient = MongoClients.create(connectionString);
            database = mongoClient.getDatabase(DBConfig.getMongoDatabase());
            logger.info("MongoDB连接成功: {}", connectionString);
        } catch (Exception e) {
            logger.error("MongoDB连接失败", e);
            throw new RuntimeException("MongoDB连接失败", e);
        }
    }
    
    public static MongoDatabase getDatabase() {
        return database;
    }
    
    public static MongoClient getClient() {
        return mongoClient;
    }
    
    public static void close() {
        if (mongoClient != null) {
            mongoClient.close();
            logger.info("MongoDB连接已关闭");
        }
    }
}