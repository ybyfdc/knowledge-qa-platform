package com.knowledgeqa.dao.mongo;

import com.knowledgeqa.dao.MongoBaseDAO;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class DetailDAO extends MongoBaseDAO {
    
    private static final String COLLECTION = "item_details";
    
    // 保存问题详情
    public void save(String itemId, String description, List<String> images, String language, String difficulty, List<String> tags) {
        Document detail = new Document()
            .append("item_id", itemId)
            .append("description", description)
            .append("images", images != null ? images : new ArrayList<>())
            .append("metadata", new Document()
                .append("language", language != null ? language : "zh-CN")
                .append("difficulty", difficulty != null ? difficulty : "初级")
                .append("tags", tags != null ? tags : new ArrayList<>()))
            .append("created_at", new Date());
        getCollection(COLLECTION).insertOne(detail);
        logger.info("问题详情保存成功: {}", itemId);
    }
    
    // 更新问题详情
    public void update(String itemId, String description, List<String> images, String language, String difficulty, List<String> tags) {
        Document update = new Document("$set", new Document()
            .append("description", description)
            .append("images", images != null ? images : new ArrayList<>())
            .append("metadata", new Document()
                .append("language", language != null ? language : "zh-CN")
                .append("difficulty", difficulty != null ? difficulty : "初级")
                .append("tags", tags != null ? tags : new ArrayList<>())));
        getCollection(COLLECTION).updateOne(new Document("item_id", itemId), update);
        logger.info("问题详情更新成功: {}", itemId);
    }
    
    // 按问题ID查询
    public Document findByItemId(String itemId) {
        return getCollection(COLLECTION).find(new Document("item_id", itemId)).first();
    }
    
    // 删除
    public void delete(String itemId) {
        getCollection(COLLECTION).deleteOne(new Document("item_id", itemId));
        logger.info("问题详情删除成功: {}", itemId);
    }
}