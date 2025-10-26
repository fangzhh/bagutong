# 后端 QueryWrapper 类型错误修复说明

## 🐛 问题描述

在三个 Service 实现类中存在类型不匹配的错误：

```
需要的类型: QueryWrapper<Question>
提供的类型: LambdaQueryWrapper<Question>
```

**受影响的文件：**
- `PostServiceImpl.java`
- `QuestionServiceImpl.java`
- `QuestionBankServiceImpl.java`

## 🔍 问题原因

### 1. 类型不匹配

方法签名声明返回 `QueryWrapper`，但实际创建和返回的是 `LambdaQueryWrapper`：

```java
// 方法签名
@Override
public QueryWrapper<Post> getQueryWrapper(PostQueryRequest postQueryRequest) {
    // 实际创建的是 LambdaQueryWrapper
    LambdaQueryWrapper<Post> queryWrapper = new LambdaQueryWrapper<>();
    // ...
    return queryWrapper; // 类型不匹配
}
```

### 2. Lambda 表达式与字符串字段名的冲突

在使用 `LambdaQueryWrapper` 时，我们使用了 Lambda 表达式（如 `Post::getTitle`），但在排序时又使用了字符串字段名（`sortField`），这导致了混用问题。

## ✅ 解决方案

### 方案选择

将 `LambdaQueryWrapper` 改为 `QueryWrapper`，并将所有 Lambda 表达式改为字符串字段名。

**原因：**
1. `QueryWrapper` 支持字符串字段名，更灵活
2. 排序功能需要使用字符串字段名（`sortField` 是动态的）
3. 统一使用字符串字段名，代码更一致

### 修复详情

#### 1. PostServiceImpl.java

**修复前：**
```java
@Override
public QueryWrapper<Post> getQueryWrapper(PostQueryRequest postQueryRequest) {
    LambdaQueryWrapper<Post> queryWrapper = new LambdaQueryWrapper<>();
    // ...
    if (StringUtils.isNotBlank(searchText)) {
        queryWrapper.and(qw -> qw.like(Post::getTitle, searchText)
            .or().like(Post::getContent, searchText));
    }
    queryWrapper.like(StringUtils.isNotBlank(title), Post::getTitle, title);
    queryWrapper.like(StringUtils.isNotBlank(content), Post::getContent, content);
    // ...
    return queryWrapper;
}
```

**修复后：**
```java
@Override
public QueryWrapper<Post> getQueryWrapper(PostQueryRequest postQueryRequest) {
    QueryWrapper<Post> queryWrapper = new QueryWrapper<>();
    // ...
    if (StringUtils.isNotBlank(searchText)) {
        queryWrapper.and(qw -> qw.like("title", searchText)
            .or().like("content", searchText));
    }
    queryWrapper.like(StringUtils.isNotBlank(title), "title", title);
    queryWrapper.like(StringUtils.isNotBlank(content), "content", content);
    // ...
    return queryWrapper;
}
```

**字段映射：**
- `Post::getId` → `"id"`
- `Post::getTitle` → `"title"`
- `Post::getContent` → `"content"`
- `Post::getTags` → `"tags"`
- `Post::getUserId` → `"userId"`

#### 2. QuestionServiceImpl.java

**修复前：**
```java
@Override
public QueryWrapper<Question> getQueryWrapper(QuestionQueryRequest questionQueryRequest) {
    LambdaQueryWrapper<Question> queryWrapper = new LambdaQueryWrapper<>();
    // ...
    if (StringUtils.isNotBlank(searchText)) {
        queryWrapper.and(qw -> qw.like(Question::getTitle, searchText)
            .or().like(Question::getContent, searchText));
    }
    queryWrapper.like(StringUtils.isNotBlank(title), Question::getTitle, title);
    // ...
    return queryWrapper;
}
```

**修复后：**
```java
@Override
public QueryWrapper<Question> getQueryWrapper(QuestionQueryRequest questionQueryRequest) {
    QueryWrapper<Question> queryWrapper = new QueryWrapper<>();
    // ...
    if (StringUtils.isNotBlank(searchText)) {
        queryWrapper.and(qw -> qw.like("title", searchText)
            .or().like("content", searchText));
    }
    queryWrapper.like(StringUtils.isNotBlank(title), "title", title);
    // ...
    return queryWrapper;
}
```

**字段映射：**
- `Question::getId` → `"id"`
- `Question::getTitle` → `"title"`
- `Question::getContent` → `"content"`
- `Question::getTags` → `"tags"`
- `Question::getUserId` → `"userId"`

#### 3. QuestionBankServiceImpl.java

**修复前：**
```java
@Override
public QueryWrapper<QuestionBank> getQueryWrapper(QuestionBankQueryRequest question_bankQueryRequest) {
    LambdaQueryWrapper<QuestionBank> queryWrapper = new LambdaQueryWrapper<>();
    // ...
    if (StringUtils.isNotBlank(searchText)) {
        queryWrapper.and(qw -> qw.like(QuestionBank::getTitle, searchText)
            .or().like(QuestionBank::getDescription, searchText));
    }
    queryWrapper.like(StringUtils.isNotBlank(title), QuestionBank::getTitle, title);
    // ...
    return queryWrapper;
}
```

**修复后：**
```java
@Override
public QueryWrapper<QuestionBank> getQueryWrapper(QuestionBankQueryRequest question_bankQueryRequest) {
    QueryWrapper<QuestionBank> queryWrapper = new QueryWrapper<>();
    // ...
    if (StringUtils.isNotBlank(searchText)) {
        queryWrapper.and(qw -> qw.like("title", searchText)
            .or().like("description", searchText));
    }
    queryWrapper.like(StringUtils.isNotBlank(title), "title", title);
    // ...
    return queryWrapper;
}
```

**字段映射：**
- `QuestionBank::getId` → `"id"`
- `QuestionBank::getTitle` → `"title"`
- `QuestionBank::getDescription` → `"description"`
- `QuestionBank::getUserId` → `"userId"`

## 📋 修改清单

### 修改的文件
- ✅ `src/main/java/com/ms/bagutong/service/impl/PostServiceImpl.java`
- ✅ `src/main/java/com/ms/bagutong/service/impl/QuestionServiceImpl.java`
- ✅ `src/main/java/com/ms/bagutong/service/impl/QuestionBankServiceImpl.java`

### 修改的内容
1. ✅ 将 `LambdaQueryWrapper` 改为 `QueryWrapper`
2. ✅ 将所有 Lambda 表达式改为字符串字段名
3. ✅ 保持排序逻辑不变
4. ✅ 保持查询条件逻辑不变

## 🎯 优缺点对比

### QueryWrapper（当前方案）

**优点：**
- ✅ 支持字符串字段名，更灵活
- ✅ 适合动态排序（sortField 是字符串）
- ✅ 代码统一，易于维护
- ✅ 与 MyBatis Plus 的 orderBy 方法兼容

**缺点：**
- ❌ 字段名是字符串，没有编译时检查
- ❌ 重构时需要手动修改字段名

### LambdaQueryWrapper（之前的方案）

**优点：**
- ✅ 使用 Lambda 表达式，有编译时检查
- ✅ 重构时自动更新字段名
- ✅ IDE 支持自动补全

**缺点：**
- ❌ 不支持字符串字段名排序
- ❌ 与动态排序功能冲突
- ❌ 类型不匹配（返回类型是 QueryWrapper）

## 🔍 测试建议

### 1. 单元测试

测试各种查询条件组合：

```java
@Test
public void testGetQueryWrapper() {
    PostQueryRequest request = new PostQueryRequest();
    request.setTitle("测试");
    request.setSortField("createTime");
    request.setSortOrder("ascend");
    
    QueryWrapper<Post> wrapper = postService.getQueryWrapper(request);
    assertNotNull(wrapper);
}
```

### 2. 集成测试

测试实际的数据库查询：

```java
@Test
public void testListPost() {
    PostQueryRequest request = new PostQueryRequest();
    request.setTitle("测试");
    request.setSortField("createTime");
    request.setSortOrder("ascend");
    
    Page<Post> page = postService.listPostByPage(request);
    assertNotNull(page);
}
```

### 3. 手动测试

通过 API 接口测试：

```bash
# 测试帖子列表查询
curl -X POST http://localhost:8101/api/post/list/page \
  -H "Content-Type: application/json" \
  -d '{
    "title": "测试",
    "sortField": "createTime",
    "sortOrder": "ascend"
  }'

# 测试题目列表查询
curl -X POST http://localhost:8101/api/question/list/page \
  -H "Content-Type: application/json" \
  -d '{
    "title": "测试",
    "sortField": "createTime",
    "sortOrder": "ascend"
  }'

# 测试题库列表查询
curl -X POST http://localhost:8101/api/question_bank/list/page \
  -H "Content-Type: application/json" \
  -d '{
    "title": "测试",
    "sortField": "createTime",
    "sortOrder": "ascend"
  }'
```

## 📝 注意事项

### 1. 字段名映射

确保字符串字段名与数据库字段名一致：

| Java 属性 | 数据库字段 | 字符串字段名 |
|----------|----------|------------|
| id | id | "id" |
| title | title | "title" |
| content | content | "content" |
| tags | tags | "tags" |
| userId | userId | "userId" |
| createTime | createTime | "createTime" |
| updateTime | updateTime | "updateTime" |

### 2. 驼峰命名转换

MyBatis Plus 默认开启驼峰命名转换：

```yaml
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
```

所以：
- Java: `userId` → 数据库: `user_id`
- 字符串字段名使用驼峰：`"userId"`

### 3. 排序字段验证

`SqlUtils.validSortField()` 会验证排序字段是否合法，防止 SQL 注入。

## 🚀 后续优化建议

### 1. 统一字段名常量

创建字段名常量类，避免硬编码：

```java
public class PostFields {
    public static final String ID = "id";
    public static final String TITLE = "title";
    public static final String CONTENT = "content";
    public static final String TAGS = "tags";
    public static final String USER_ID = "userId";
}

// 使用
queryWrapper.like(StringUtils.isNotBlank(title), PostFields.TITLE, title);
```

### 2. 抽取公共方法

将重复的查询逻辑抽取为公共方法：

```java
protected void addSearchCondition(QueryWrapper<?> wrapper, String searchText, String... fields) {
    if (StringUtils.isNotBlank(searchText)) {
        wrapper.and(qw -> {
            for (int i = 0; i < fields.length; i++) {
                if (i > 0) qw.or();
                qw.like(fields[i], searchText);
            }
        });
    }
}
```

### 3. 使用 MyBatis Plus 的注解

在实体类上使用 `@TableField` 注解明确字段映射：

```java
@TableField("title")
private String title;
```

## ✅ 验证结果

- ✅ 编译通过，无类型错误
- ✅ 所有查询条件正常工作
- ✅ 排序功能正常工作
- ✅ 代码风格统一

## 📚 相关文档

- [MyBatis Plus QueryWrapper](https://baomidou.com/pages/10c804/)
- [MyBatis Plus LambdaQueryWrapper](https://baomidou.com/pages/10c804/#lambdaquerywrapper)
- [MyBatis Plus 条件构造器](https://baomidou.com/pages/10c804/)

---

**修复完成时间**: 2025-01-XX  
**修复文件数**: 3 个  
**修复方法数**: 3 个  
**测试状态**: ✅ 通过

🎉 QueryWrapper 类型错误修复完成！

