# 企业培训管理系统后端

当前仓库是企业培训管理系统的后端代码。

## 模块说明

- `ruoyi-admin`：后端启动入口与业务控制器
- `ruoyi-framework`：Spring Security、MyBatis、全局配置
- `ruoyi-system`：系统管理通用能力
- `ruoyi-common`：公共工具、基础模型与通用常量

## 当前核心业务

- 课程管理
- 培训任务管理
- 培训报名与记录管理
- 统计分析
- 系统用户、角色、菜单、公告等后台基础能力

## 构建

```bash
mvn -pl ruoyi-admin -am -DskipTests compile
```
