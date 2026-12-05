# 幕间集 · 中国音乐剧推荐管理系统

**简体中文** | [English](README.en.md)

一个面向音乐剧观众和管理员的剧目推荐与演出管理系统，使用 Java 21、Spring Boot 3.2、Thymeleaf、MyBatis-Plus 和 MySQL。

## 功能

- 按剧目、剧场或城市查找演出，浏览剧目详情和近期场次。
- 注册后可收藏、评分、评论、标记已看，并根据观剧偏好查看推荐。
- 管理员可维护剧目和演出、审核修改建议、管理用户和首页推荐。
- 配置 DeepSeek 后可使用自然语言推荐、简介生成和用户分析。

## 界面截图

截图来自本地运行的项目，剧目和场次为演示数据。

| 登录 | 剧目列表 |
| --- | --- |
| ![幕间集登录页](screenshots/login.png) | ![剧目列表和筛选](screenshots/musicals.png) |

### 剧目详情

![剧目详情和演出场次](screenshots/musical-detail.png)

## 本地运行

准备 JDK 21、Maven 3.8+ 和 MySQL 8。在 MySQL 中创建使用 `utf8mb4` 的 `musical_recommend` 数据库，然后导入根目录的 `schema.sql`。建表脚本用于初始化空库，剧目和演出数据可按需导入或在管理后台添加。

```sql
CREATE DATABASE musical_recommend CHARACTER SET utf8mb4;
```

在项目根目录执行（以下为 Windows PowerShell）：

```powershell
mysql -u YOUR_DB_USER -p --default-character-set=utf8mb4 -e "SOURCE schema.sql" musical_recommend
$env:DB_USERNAME = 'YOUR_DB_USER'
$env:DB_PASSWORD = Read-Host 'MySQL password' -MaskInput
mvn spring-boot:run
```

打开 <http://localhost:8080>，通过注册页创建账号。需要管理后台时，在自己的本地数据库中将该账号的 `用户.角色` 字段设置为 `admin`，再重新登录。

| 环境变量 | 说明 |
| --- | --- |
| `DB_USERNAME` / `DB_PASSWORD` | 本地 MySQL 凭据 |
| `JDBC_URL` | 可选，自定义 JDBC 连接地址 |
| `DEEPSEEK_API_KEY` | 可选，使用 AI 功能时从运行环境提供 |

## 目录

- `src/main/java/com/musical/`：控制器、业务逻辑、实体和 Mapper
- `src/main/resources/`：Thymeleaf 模板、静态文件和应用配置
- `schema.sql`：初始化数据库的建表脚本
- `screenshots/`：界面截图
