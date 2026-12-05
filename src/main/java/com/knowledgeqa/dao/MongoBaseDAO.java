package com.knowledgeqa.dao;

import com.knowledgeqa.util.MongoDBUtil;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class MongoBaseDAO {
    protected static final Logger logger = LoggerFactory.getLogger(MongoBaseDAO.class);
    
    protected MongoDatabase getDatabase() {
        return MongoDBUtil.getDatabase();
    }
    
    protected MongoCollection<Document> getCollection(String collectionName) {
        return getDatabase().getCollection(collectionName);
    }
}