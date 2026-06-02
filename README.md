# 考勤管理系统

> **姓名**：李袖宗 &emsp; **学号**：42411190
>
> Java EE 开发实践 · 课程期末项目

基于 Spring Boot 3.2 + Spring Security + JPA + Thymeleaf 的 Java EE 考勤管理实践项目。

## 技术栈

| 技术 | 版本 |
|------|------|
| JDK | 17 |
| Spring Boot | 3.2.5 |
| Spring Security | 6.x |
| Spring Data JPA | 3.x |
| Thymeleaf | 3.x |
| Bootstrap | 5.3.3 |
| Font Awesome | 6.5.2 |
| Apache POI | 5.2.3 |
| Lombok | 1.18.44 |
| H2 / MySQL | — |

## 功能模块

### 已实现 ✅

- **用户认证与授权** — 登录/注册，角色访问控制（ADMIN/TEACHER/STUDENT）
- **仪表盘** — 统计概览（学生/课程/考勤/教师数量）
- **学生管理** — CRUD、分页、搜索、详情
- **课程管理** — CRUD、分页、搜索、上课时间配置
- **考勤打卡** — 课程选择、时间自动填充、迟到判断、时间窗口限制
- **考勤记录** — 分页列表、多条件筛选（日期/课程/状态）、快速筛选
- **批量导入** — Excel 学生名单上传→自动同步学生信息→批量生成考勤记录
- **考勤统计** — 学生/课程维度统计、出勤率、状态分布、快速周期筛选
- **请假管理** — 学生提交申请、教师审批（批准/拒绝）、状态跟踪
- **数据导出** — 考勤记录导出为 Excel 文件
- **全局异常处理** — `@ControllerAdvice` 统一错误处理
- **Thymeleaf 组件复用** — navbar 片段提取

## 快速启动

```bash
# 默认 H2 内存数据库模式
mvn spring-boot:run

# MySQL 模式
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

访问：`http://localhost:8080`

## 测试账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | 123456 |
| 教师 | teacher1 | 123456 |
| 教师 | teacher2 | 123456 |
| 学生 | 2023001 | 123456 |
| 学生 | 2023002 | 123456 |

## 项目结构

```
src/main/java/com/example/attendance/
  ├── AttendanceSystemApplication.java
  ├── config/            # 安全配置、数据初始化、全局异常
  ├── controller/        # 控制器（Home/Login/Admin/Student/Course/Attendance/Leave/Export）
  ├── dto/               # 数据传输对象
  ├── entity/            # 实体类（User/Student/Course/CourseSelection/Attendance/LeaveApplication）
  ├── repository/        # JPA 仓库
  ├── service/           # 业务接口 + impl 实现
  └── util/              # 工具类

src/main/resources/
  ├── application.yml    # 配置（多 profile）
  ├── templates/         # Thymeleaf 模板
  │   ├── fragments/     # 可复用组件
  │   ├── admin/         # 用户管理
  │   ├── student/       # 学生管理
  │   ├── course/        # 课程管理
  │   ├── attendance/    # 考勤（打卡/列表/导入/统计）
  │   └── leave/         # 请假（申请/记录/审批）
  └── static/css/        # 静态资源

src/test/java/           # 单元测试
```

## Excel 导入格式

学生名单导入（7列）：

| A | B | C | D | E | F | G |
|---|---|---|---|---|---|---|
| 学号 | 姓名 | 性别 | 学院 | 年级 | 专业 | 班级 |

导入时选择目标课程，系统自动：创建新学生 / 更新已有学生信息 / 生成正常考勤记录。

## 运行测试

```bash
mvn test
```
