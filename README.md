# REST Assured + Java + TestNG API 自动化测试框架

[English README](README.en.md)

这是一个基于 REST Assured、Java 和 TestNG 的 API 自动化测试框架。项目覆盖文章 API 的认证和 CRUD 流程，并通过数据驱动、请求/响应脱敏附件、Allure 报告、Docker 运行环境以及 Jenkins、GitHub Actions、GitLab CI 展示可落地的 API 测试工程实践。

## 核心能力

- **认证 API 测试**：登录后将 Token 写入共享 `RequestSpecification`，供后续请求复用。
- **完整 CRUD 流程**：覆盖文章创建、查询、更新、删除，并验证删除后的 `404` 响应。
- **数据驱动**：通过 JSON 文件和 TestNG `DataProvider` 参数化测试场景。
- **清晰分层**：路由、客户端封装、DTO、fixture、测试数据、断言与测试用例职责分离。
- **可追溯报告**：Allure 报告附加请求和响应内容，并自动脱敏 `password`、`token` 字段。
- **稳定性设计**：统一配置 HTTP 连接与响应超时；清理逻辑确保失败后仍尽力删除创建的数据。
- **CI/CD 就绪**：支持 Docker 容器化执行，并提供 Jenkins、GitHub Actions 与 GitLab CI 配置。

## 技术栈

| 领域 | 技术 |
| --- | --- |
| 语言 | Java 21 |
| 构建与依赖管理 | Maven Wrapper / Maven 3.9+ |
| API 自动化 | REST Assured |
| 测试框架 | TestNG |
| 数据序列化与校验 | Jackson、JSON Schema Validator |
| 测试报告 | Allure、JUnit XML / Surefire 报告 |
| 容器运行环境 | Docker、Eclipse Temurin 21 |
| CI/CD | Jenkins、GitHub Actions、GitLab CI |

## 架构

```mermaid
flowchart TB
    Tests[tests\nTestNG 测试] --> Setup[fixtures/TestSetup\n认证与共享配置]
    Tests --> DataProvider[dataproviders\nJSON 数据驱动]
    Setup --> Users[TestUserProvider\n环境变量账号]
    Setup --> Clients[scripts\nUserApiClient / ArticleApiClient]
    Clients --> Routes[endpoints/ApiRoutes]
    Clients --> DTO[payload\n请求与响应 DTO]
    Setup --> Filter[AllureRequestResponseFilter\n请求/响应脱敏附件]
    Tests --> Assertions[AssertUtils\n状态码与业务断言]
    Filter --> Allure[allure-results]
    CI[Jenkins / GitHub Actions / GitLab CI] --> Docker[Docker 测试运行环境]
    Docker --> Tests
    Allure --> CI
```

## 项目结构

```text
.
├── .github/workflows/       # GitHub Actions 工作流
├── src/test/java/api/
│   ├── dataproviders/       # TestNG 数据提供者
│   ├── endpoints/           # API 基础地址和相对路径
│   ├── filters/             # Allure 请求/响应附件与脱敏
│   ├── fixtures/            # 登录、超时与共享 RequestSpecification
│   ├── payload/             # 请求和响应 DTO
│   ├── scripts/             # 可复用 API 客户端封装
│   ├── testdata/            # 测试场景数据对象
│   ├── tests/               # TestNG 测试用例
│   └── utils/               # JSON 读取、断言与测试账号提供者
├── src/test/resources/
│   ├── articles/            # JSON 测试数据
│   ├── schemas/             # JSON Schema 文件
│   └── allure.properties    # Allure 配置
├── Dockerfile                # Java 21 测试运行环境
├── Jenkinsfile               # Jenkins Declarative Pipeline
├── .gitlab-ci.yml            # GitLab CI 配置
├── testng.xml                # 核心 API 测试套件
└── testng-practice.xml       # 独立的 HTTPBin 练习套件
```

## 工作机制

### 认证与测试配置

`TestSetup` 在每个 TestNG 类执行前读取 `loginUser` 参数，从环境变量或本地 `.env` 取得对应账号，登录后创建带有 `Authorization: Token ...` 的共享请求配置。环境变量优先于 `.env`，因此同一套代码可无修改运行在本地和 CI 环境中。

### 数据驱动 CRUD

`ArticleDataProviders` 从 `src/test/resources/articles/article.json` 读取测试数据。`ArticleCrudTest` 依次执行创建、查询、更新、再次查询、删除及删除后查询，并在 `finally` 中尽力清理未删除的文章。

### Allure 可观测性与脱敏

`AllureRequestResponseFilter` 将 HTTP 请求和响应附加到 Allure 测试结果；`password` 和 `token` 字段会替换为 `***`。报告有助于排查接口问题，但生成的完整报告、原始日志和测试结果不应提交 Git。

## 前置条件

- JDK 21
- Maven 3.9+（项目建议使用 Maven Wrapper）
- 可访问的目标 API 与有效测试账号
- Docker（仅本地容器化运行或 Jenkins Pipeline 需要）

验证环境：

```powershell
java -version
.\mvnw.cmd --version
```

## 安装与配置

```bash
git clone <repository-url>
cd hello-cicd
```

复制环境变量模板：

```powershell
Copy-Item .env.example .env
```

编辑 `.env`，填写真实测试数据：

```env
BASE_URL=https://conduit-api.bondaracademy.com/api
ADMIN_EMAIL=
ADMIN_PASSWORD=
USER1_EMAIL=
USER1_PASSWORD=
USER2_EMAIL=
USER2_PASSWORD=
```

`.env` 已被 Git 忽略，绝不能提交。CI 中请使用同名的 Secret 或 Credentials，而不是提交账号密码。

## 运行测试与报告

```powershell
# 运行核心 TestNG API 套件
.\mvnw.cmd test

# 运行独立的 HTTPBin 语法练习套件
.\mvnw.cmd "-Dtestng.suite.file=testng-practice.xml" test

# 生成并打开 Allure 报告
.\mvnw.cmd allure:serve
```

原始 Allure 结果写入 `allure-results/`；Surefire/TestNG 输出写入 `target/surefire-reports/` 和 `test-output/`。它们都是运行产物，已被 Git 忽略。

## Docker

构建测试运行镜像：

```bash
docker build -t hello-cicd-test-runner .
```

以本地工作区作为输出目录运行测试。PowerShell 示例：

```powershell
docker run --rm `
  -e BASE_URL `
  -e USER1_EMAIL `
  -e USER1_PASSWORD `
  -e USER2_EMAIL `
  -e USER2_PASSWORD `
  -v "${PWD}:/workspace" `
  -w /workspace `
  hello-cicd-test-runner `
  sh -c 'chmod +x mvnw && ./mvnw --batch-mode --no-transfer-progress clean test'
```

请通过 shell 环境变量或安全的密钥注入方式提供凭据，避免在命令历史中直接写出密码。

## CI/CD

仓库提供三种 CI 配置：

| 平台 | 配置文件 | 触发方式 / 产物 |
| --- | --- | --- |
| Jenkins | `Jenkinsfile` | 每 30 分钟或手动执行；发布 Allure、JUnit 并归档结果 |
| GitHub Actions | `.github/workflows/api-tests.yml` | `main` 分支 push 或手动执行；上传 Allure 与 Surefire artifact |
| GitLab CI | `.gitlab-ci.yml` | 执行 Maven 测试并保存 Allure 与 Surefire artifact |

### Jenkins Pipeline

`Jenkinsfile` 面向具备 Git 和 Docker 权限、标签为 `qa-agent` 的 Jenkins agent：

```mermaid
flowchart LR
    A[定时或手动构建] --> B[清理工作区并检出代码]
    B --> C[校验 Git 与 Docker 权限]
    C --> D[构建 Java 21 Docker 镜像]
    D --> E[校验构建参数]
    E --> F[诊断 API 登录连通性]
    F --> G[在容器中运行 Maven/TestNG]
    G --> H[发布 JUnit 与 Allure 结果]
    H --> I[归档报告与测试输出]
```

Jenkins 需要以下配置：

- 构建参数：`BASE_URL`、`ADMIN_EMAIL`、`USER1_EMAIL`、`USER2_EMAIL`。
- **Secret text** 凭据：`ADMIN_PASSWORD`、`USER1_PASSWORD`、`USER2_PASSWORD`。
- Jenkins Allure Plugin 与已配置的 Allure command-line tool。

GitHub Actions 中应创建 `BASE_URL`、`USER1_EMAIL`、`USER1_PASSWORD`、`USER2_EMAIL`、`USER2_PASSWORD` secrets。GitLab CI 中同样应通过受保护的 CI/CD Variables 提供凭据。

## 执行证据与截图

不要提交完整 Allure 报告、原始 Jenkins 控制台日志、`allure-results/` 或 `target/` 等生成产物。对于仓库首页，建议只保留三张经过脱敏的代表性截图：

| 截图 | 放置路径 | 证明内容 |
| --- | --- | --- |
| Allure 测试结果 | `docs/images/allure-suite.png` | API 场景真实运行、通过状态、请求/响应附件 |
| Jenkins 构建历史 | `docs/images/jenkins-build-history.png` | Pipeline 持续执行与测试趋势 |
| Jenkins 成功日志 | `docs/images/jenkins-success-log.png` | Maven 测试、Allure 发布/归档、构建成功 |

### Allure 测试结果

![Allure 测试执行结果](docs/images/allure-suite.png)

### Jenkins Pipeline 历史

![Jenkins Pipeline 历史](docs/images/jenkins-build-history.png)

### Jenkins 成功构建

![Jenkins 成功构建](docs/images/jenkins-success-log.png)

提交前请遮挡内网 IP、主机名、用户名、构建目录、Token、邮箱、密码及其他环境信息。完整报告和原始日志应继续保留在 CI 平台的 artifact 中。

## 安全说明

- 不要提交 `.env`、Token、密码、真实账号或生成的报告。
- 不要在日志中输出完整认证 Token、密码或请求中的敏感字段。
- 使用 Jenkins Credentials、GitHub Secrets 或 GitLab CI/CD Variables 管理凭据。
- 若凭据曾出现在截图、日志或提交历史中，应立即轮换。

## 如何扩展

1. 在 `scripts/` 中为新的业务资源增加 API client，并将接口路径集中在 `ApiRoutes`。
2. 为新接口分别增加正常、认证失败、资源不存在和参数校验失败等场景。
3. 为可复用输入增加 JSON 数据及 `DataProvider`，避免在用例中重复硬编码。
4. 为关键响应增加 DTO 字段断言或 JSON Schema 校验。
5. 将需要独立运行的练习或非核心服务场景放入单独的 TestNG suite，避免影响核心套件稳定性。
