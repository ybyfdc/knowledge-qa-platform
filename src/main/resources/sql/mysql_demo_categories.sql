USE knowledge_qa;

INSERT INTO categories (category_id, name, parent_id) VALUES 
(1, 'Technology', NULL),
(2, 'Life', NULL),
(3, 'Education', NULL),
(4, 'Java', 1),
(5, 'Python', 1),
(6, 'Food', 2);
