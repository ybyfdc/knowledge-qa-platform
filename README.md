# 知识问答平台

这是一个 Java Swing 桌面课程项目。应用支持注册与登录、发布和分类查询问题、评论及数据统计。关系型数据使用 MySQL，问题详情和评论使用 MongoDB。

公开版注册只需用户名和密码，密码以 BCrypt 哈希存储。项目启动后使用自行初始化的本地数据库。

## 本机运行

准备 JDK 17、Maven、MySQL 和 MongoDB。首次运行请准备一个全新的本地数据库按顺序执行以下 MySQL 脚本，路径均在 src/main/resources/sql 下。

1. mysql_schema.sql
2. mysql_views.sql
3. mysql_procedures.sql
4. mysql_triggers.sql
5. mysql_demo_categories.sql（可选，添加演示分类）

复制 src/main/resources/db.properties.example 为同目录的 db.properties，填写你自己的本地数据库账号和密码。开发演示时可以让 MySQL 的主库和读库连接指向同一个库。如果需要初始化 MongoDB 索引，可运行 src/main/resources/sql/mongodb_indexes.js。

在项目根目录执行：

~~~powershell
mvn -DskipTests package
mvn compile exec:java "-Dexec.mainClass=com.knowledgeqa.ui.LoginUI"
~~~

启动后可以用虚构数据注册账号，尝试发布问题、查询和评论。部分测试需要运行中的数据库。

普通账号可通过注册界面创建。若要演示管理功能，可在自己的本地库中将该账号的 role 更新为 ADMIN。
