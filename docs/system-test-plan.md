# HR招聘系统测试方案

## 1. 测试策略

### 1.1 分层策略
- 单元测试：聚焦 Service/Rule/StateMachine 纯业务逻辑，Mock 掉 Repository/Adapter。
- 集成测试：聚焦 Repository + JPA + 多租户字段隔离，使用嵌入式 H2。
- 接口测试：聚焦 Controller 参数校验、统一返回结构、异常映射。
- 权限测试：聚焦请求头上下文注入（`X-Tenant-Id`/`X-User-Id`/`X-Trace-Id`）与缺失场景。
- 多租户隔离测试：验证 tenant 维度查询不会越权读取。
- AI模块 Mock 测试：所有 AI Adapter 全部 Mock，覆盖成功/失败双分支。
- 异步任务测试：直接调用异步处理器方法，验证任务状态与结果状态推进。
- 异常流程测试：覆盖 AI 超时、空结果、非法状态、无数据可评估等路径。

### 1.2 覆盖重点模块
- AI人才画像：`talentprofile`
- AI筛选简历：`resumescreening`
- AI薪酬带宽：`salaryband`
- AI面试：`interview`
- AI笔试：`exam`
- AI考勤：`attendance`
- AI考核：`performance`

## 2. 测试清单

### 2.1 单元测试
- `TalentProfileGenerationServiceImplTest`：生成成功、AI失败落库。
- `ResumeScreeningAsyncProcessorImplTest`：单条筛选成功、AI异常失败。
- `SalaryBandAiSummaryServiceImplTest`：AI总结成功、AI异常记录失败。
- `InterviewServiceImplAiTest`：问题生成为空异常、无答案评估异常。
- `ExamServiceImplTest`：生成成功、AI返回空题异常。
- `AttendanceServiceImplTest`：分析成功、AI异常失败。
- `PerformanceAiSummaryServiceImplTest`：总结成功、AI异常失败。

### 2.2 集成测试
- `CandidateRepositoryMultiTenantIsolationTest`
  - 同一表写入两个租户数据
  - 验证 `findByIdAndTenantIdAndDeletedFalse` 只返回本租户数据

### 2.3 接口测试
- 现有 Controller 测试延续使用 `WebMvcTest`：
  - `TalentProfileControllerTest`
  - `ResumeControllerTest`
  - `ResumeScreeningControllerTest`
  - `InterviewControllerTest`
  - `ExamControllerTest`
  - `AttendanceControllerTest`
  - `PerformanceControllerTest`
  - 统一验证 `SYS_400_001` 参数错误返回

### 2.4 权限测试
- `TenantUserInterceptorTest`
  - Header 注入上下文
  - 无 traceId 自动生成
  - 请求完成后上下文清理

### 2.5 多租户隔离测试
- `CandidateRepositoryMultiTenantIsolationTest`

### 2.6 AI 模块 Mock 测试
- 人才画像：`TalentProfileGenerationServiceImplTest`
- 简历筛选：`ResumeScreeningAsyncProcessorImplTest`
- 薪酬带宽：`SalaryBandAiSummaryServiceImplTest`
- 面试：`InterviewServiceImplAiTest`
- 笔试：`ExamServiceImplTest`
- 考勤：`AttendanceServiceImplTest`
- 考核：`PerformanceAiSummaryServiceImplTest`

### 2.7 异步任务测试
- `ResumeScreeningAsyncProcessorImplTest`
  - `PENDING -> RUNNING -> SUCCESS`
  - AI 异常时结果置 `FAILED`，任务汇总更新

### 2.8 异常流程测试
- AI 空结果：面试、笔试
- AI 调用异常：人才画像、简历筛选、薪酬、考勤、考核
- 业务前置不满足：面试评估无答案

## 3. 测试代码生成计划

1. 盘点现有测试基线（Controller 参数校验 + 部分 Service 正向）。
2. 为 7 个 AI 业务模块补齐“成功+失败”双分支单元测试。
3. 补异步处理器测试，验证状态机与汇总逻辑。
4. 补权限上下文拦截器测试。
5. 补多租户 Repository 集成测试并关闭 Flyway（避免 MySQL 方言迁移影响 H2）。
6. 执行 `mvn test` 全量回归，修复编译与断言问题。

## 4. 各模块测试代码

- AI人才画像：`backend/src/test/java/com/recruitment/system/talentprofile/service/TalentProfileGenerationServiceImplTest.java`
- AI筛选简历：`backend/src/test/java/com/recruitment/system/resumescreening/service/ResumeScreeningAsyncProcessorImplTest.java`
- AI薪酬带宽：`backend/src/test/java/com/recruitment/system/salaryband/service/SalaryBandAiSummaryServiceImplTest.java`
- AI面试：`backend/src/test/java/com/recruitment/system/interview/service/InterviewServiceImplAiTest.java`
- AI笔试：`backend/src/test/java/com/recruitment/system/exam/service/ExamServiceImplTest.java`
- AI考勤：`backend/src/test/java/com/recruitment/system/attendance/service/AttendanceServiceImplTest.java`
- AI考核：`backend/src/test/java/com/recruitment/system/performance/service/PerformanceAiSummaryServiceImplTest.java`
- 权限测试：`backend/src/test/java/com/recruitment/system/common/config/TenantUserInterceptorTest.java`
- 多租户隔离：`backend/src/test/java/com/recruitment/system/multitenancy/CandidateRepositoryMultiTenantIsolationTest.java`
