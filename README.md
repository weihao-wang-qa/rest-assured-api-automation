# REST Assured + Java + TestNG API 测试框架

[English README](README.en.md)

这是一个用于练习和运行 REST API 自动化测试的 Maven 项目。它使用 REST Assured 发起请求、TestNG 组织测试、Allure 生成报告，并通过 `.env` 管理本地测试环境配置和账号密码。

## 功能

- 支持登录并在后续请求中自动携带认证 Token
- 支持 JSON 文件驱动的参数化测试
- 支持文章的创建、查询、更新、删除（CRUD）流程
- 为 Allure 附加请求与响应详情，并对 `password`、`token` 字段脱敏
- 统一设置连接超时和响应超时
- 可接入 GitHub Actions 或 Jenkins CI

## 环境要求

- JDK 21
- Maven 3.9 或更高版本
- 可访问的目标 API 环境及有效测试账号

验证环境：

```bash
java -version
.\mvnw.cmd --version
```

## 快速开始

1. 克隆项目并进入项目目录。
2. 复制环境变量模板：

```bash
cp .env.example .env
```

Windows PowerShell：

```powershell
Copy-Item .env.example .env
```

3. 编辑 `.env`，填入 `BASE_URL` 以及 `USER1_EMAIL`、`USER1_PASSWORD` 等真实测试数据。
4. 运行测试：

```bash
.\mvnw.cmd test
```

`.env` 含有敏感信息，已被 Git 忽略，不应提交。CI 中请在 GitHub Secrets 或 Jenkins Credentials 中配置同名环境变量，不要提交账号密码。

## 环境变量

| 变量 | 必填 | 说明 |
| --- | --- | --- |
| `BASE_URL` | 是 | API 基础地址，例如 `https://example.com/api` |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | 按需 | 管理员测试账号 |
| `USER1_EMAIL` / `USER1_PASSWORD` | 当前套件必填 | `testng.xml` 中配置的登录账号 |
| `USER2_EMAIL` / `USER2_PASSWORD` | 按需 | 第二个普通测试账号 |

系统环境变量优先于 `.env` 文件中的值，这使同一套代码可用于本地与 CI 环境。

## 运行测试与报告

运行完整 TestNG 套件：

```bash
.\mvnw.cmd test
```

生成并打开 Allure 报告：

```bash
.\mvnw.cmd allure:serve
```

测试原始结果输出到 `allure-results/`；它是运行产物，已被忽略，不应提交到 Git。

## 项目结构

```text
src/test/java/api/
├── dataproviders/  # TestNG 数据提供者
├── endpoints/      # API 基础地址和相对路径
├── filters/        # Allure 请求/响应附件与脱敏
├── fixtures/       # 测试前置条件与统一 RequestSpecification
├── payload/        # 请求/响应数据对象
├── scripts/        # API 客户端封装
├── testdata/       # 测试场景数据对象
├── tests/          # TestNG 测试用例
└── utils/          # JSON 读取、测试账号提供者
src/test/resources/
├── articles/       # JSON 测试数据
└── allure.properties
```

## CI 环境

项目优先从系统环境变量读取配置，读取不到时才使用本地 `.env`。因此无需修改 Java 代码，即可接入 GitHub Actions 或 Jenkins。

CI 中应配置：

```text
BASE_URL
USER1_EMAIL
USER1_PASSWORD
```

Linux CI Agent 中使用 Maven Wrapper：

```bash
./mvnw --batch-mode test
```

将 `allure-results/` 和 `target/surefire-reports/` 保存为 CI 构建产物；不要提交测试产物或真实凭据。

## 后续练习建议

- 为每个接口增加正常与异常场景，例如 401、404、422。
- 将请求 DTO 和响应 DTO 分离，避免把服务端生成字段提交回 API。
- 使用固定测试数据，并验证删除后返回 404，以暴露不完整的数据清理。
- 将 CRUD 流程拆成独立可运行的接口测试，或明确保留为端到端流程测试。
