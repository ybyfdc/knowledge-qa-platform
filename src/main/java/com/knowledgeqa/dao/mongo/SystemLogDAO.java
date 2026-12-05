package com.knowledgeqa.dao.mongo;

import com.knowledgeqa.dao.MongoBaseDAO;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SystemLogDAO extends MongoBaseDAO {

    private static final String COLLECTION = "system_logs";

    // 记录系统日志
    public void insert(String userId, String logType, String logLevel, String message, String operation) {
        Document log = new Document()
            .append("user_id", userId)
            .append("log_type", logType)
            .append("log_level", logLevel)
            .append("message", message)
            .append("action_detail", new Document()
                .append("operation", operation != null ? operation : "UNKNOWN"))
            .append("timestamp", new Date());
        getCollection(COLLECTION).insertOne(log);
    }

    // 按用户查询
    public List<Document> findByUser(String userId, int limit) {
        return getCollection(COLLECTION)
            .find(new Document("user_id", userId))
            .sort(new Document("timestamp", -1))
            .limit(limit)
            .into(new ArrayList<>());
    }

    // 按类型查询
    public List<Document> findByType(String logType, int limit) {
        return getCollection(COLLECTION)
            .find(new Document("log_type", logType))
            .sort(new Document("timestamp", -1))
            .limit(limit)
            .into(new ArrayList<>());
    }
}