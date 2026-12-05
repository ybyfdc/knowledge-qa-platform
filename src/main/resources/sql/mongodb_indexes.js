db = db.getSiblingDB('knowledge_qa');

db.action_logs.createIndex({ user_id: 1, created_at: -1 });
db.action_logs.createIndex({ item_id: 1 });
db.comments.createIndex({ item_id: 1, created_at: -1 });
db.comments.createIndex({ user_id: 1 });
db.item_details.createIndex({ item_id: 1 }, { unique: true });
db.system_logs.createIndex({ log_type: 1, timestamp: -1 });
db.system_logs.createIndex({ user_id: 1 });
