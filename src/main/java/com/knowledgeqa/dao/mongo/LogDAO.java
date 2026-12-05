package com.knowledgeqa.dao.mongo;

import com.knowledgeqa.dao.MongoBaseDAO;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class LogDAO extends MongoBaseDAO {
    
    private static final String COLLECTION = "action_logs";
    
    // 记录行为日志
    public void logAction(String userId, String itemId, String actionType, Integer duration, String clientType, String ip) {
        Document log = new Document()
            .append("user_id", userId)
            .append("item_id", itemId)
            .append("action_type", actionType)
            .append("duration_seconds", duration)
            .append("client_info", new Document()
                .append("client_type", clientType)
                .append("ip", ip))
            .append("created_at", new Date());
        getCollection(COLLECTION).insertOne(log);
        logger.info("行为日志记录成功: {} - {}", userId, actionType);
    }
    
    // 按用户查询
    public List<Document> findByUser(String userId, int limit) {
        return getCollection(COLLECTION)
            .find(new Document("user_id", userId))
            .sort(new Document("created_at", -1))
            .limit(limit)
            .into(new ArrayList<>());
    }
    
    // 按问题查询
    public List<Document> findByItem(String itemId, int limit) {
        return getCollection(COLLECTION)
            .find(new Document("item_id", itemId))
            .sort(new Document("created_at", -1))
            .limit(limit)
            .into(new ArrayList<>());
    }
    
    // 按类型查询
    public List<Document> findByActionType(String actionType, int limit) {
        return getCollection(COLLECTION)
            .find(new Document("action_type", actionType))
            .sort(new Document("created_at", -1))
            .limit(limit)
            .into(new ArrayList<>());
    }
}