package com.knowledgeqa.dao.mongo;

import com.knowledgeqa.dao.MongoBaseDAO;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CommentDAO extends MongoBaseDAO {
    
    private static final String COLLECTION = "comments";
    
    // 发表评论
    public void insert(String userId, String itemId, String content, Integer rating, List<String> tags) {
        Document comment = new Document()
            .append("user_id", userId)
            .append("item_id", itemId)
            .append("content", content)
            .append("rating", rating)
            .append("tags", tags != null ? tags : new ArrayList<>())
            .append("parent_comment_id", null)
            .append("created_at", new Date())
            .append("updated_at", new Date());
        getCollection(COLLECTION).insertOne(comment);
        logger.info("评论发表成功: {} - {}", userId, itemId);
    }
    
    // 回复评论
    public void reply(String userId, String itemId, String content, String parentCommentId) {
        Document comment = new Document()
            .append("user_id", userId)
            .append("item_id", itemId)
            .append("content", content)
            .append("rating", 0)
            .append("tags", new ArrayList<>())
            .append("parent_comment_id", parentCommentId)
            .append("created_at", new Date())
            .append("updated_at", new Date());
        getCollection(COLLECTION).insertOne(comment);
        logger.info("回复评论成功: {}", parentCommentId);
    }
    
    // 按问题查询评论
    public List<Document> findByItem(String itemId, int limit) {
        return getCollection(COLLECTION)
            .find(new Document("item_id", itemId))
            .sort(new Document("created_at", -1))
            .limit(limit)
            .into(new ArrayList<>());
    }
    
    // 按用户查询评论
    public List<Document> findByUser(String userId, int limit) {
        return getCollection(COLLECTION)
            .find(new Document("user_id", userId))
            .sort(new Document("created_at", -1))
            .limit(limit)
            .into(new ArrayList<>());
    }
    
    // 统计平均评分
    public double getAverageRating(String itemId) {
        List<Document> result = getCollection(COLLECTION)
            .aggregate(List.of(
                new Document("$match", new Document("item_id", itemId)),
                new Document("$group", new Document("_id", null)
                    .append("avgRating", new Document("$avg", "$rating")))
            ))
            .into(new ArrayList<>());
        if (result.isEmpty()) return 0.0;
        return result.get(0).getDouble("avgRating");
    }
    
    // 统计评论数
    public long countByItem(String itemId) {
        return getCollection(COLLECTION).countDocuments(new Document("item_id", itemId));
    }
    
    // 删除评论
    public void delete(String commentId) {
        getCollection(COLLECTION).deleteOne(new Document("_id", new ObjectId(commentId)));
        logger.info("评论删除成功: {}", commentId);
    }
}