import { Layout, Menu } from 'antd';
import { Route, Routes, useLocation, useNavigate } from 'react-router-dom';
import JobDetailPage from './pages/jobs/JobDetailPage';
import JobListPage from './pages/jobs/JobListPage';
import ResumeListPage from './pages/resume-screening/ResumeListPage';
import ResumeUploadPage from './pages/resume-screening/ResumeUploadPage';
import ScreeningResultPage from './pages/resume-screening/ScreeningResultPage';
import ScreeningTaskCreatePage from './pages/resume-screening/ScreeningTaskCreatePage';
import TalentProfileEditConfirmPage from './pages/talent-profile/TalentProfileEditConfirmPage';
import TalentProfileGeneratePage from './pages/talent-profile/TalentProfileGeneratePage';
import TalentProfileHistoryPage from './pages/talent-profile/TalentProfileHistoryPage';
import TalentProfileResultPage from './pages/talent-profile/TalentProfileResultPage';
import InterviewDetailPage from './pages/interview/InterviewDetailPage';
import InterviewPlanPage from './pages/interview/InterviewPlanPage';
import ExamPaperDetailPage from './pages/exam/ExamPaperDetailPage';
import ExamPaperPage from './pages/exam/ExamPaperPage';
import AttendanceDataPage from './pages/attendance/AttendanceDataPage';
import AttendanceAnalysisPage from './pages/attendance/AttendanceAnalysisPage';
import PerformanceAssessmentPage from './pages/performance/PerformanceAssessmentPage';
import AiConfigCenterPage from './pages/ai-config-center/AiConfigCenterPage';

const { Header, Content } = Layout;

function App() {
  const location = useLocation();
  const navigate = useNavigate();

  const selectedKey = location.pathname.startsWith('/jobs')
    ? '/jobs'
    : location.pathname.startsWith('/talent-profiles')
      ? '/talent-profiles/generate'
      : location.pathname.startsWith('/resume-screening/upload')
        ? '/resume-screening/upload'
        : location.pathname.startsWith('/resume-screening/list')
          ? '/resume-screening/list'
          : location.pathname.startsWith('/interviews')
            ? '/interviews/plans'
            : location.pathname.startsWith('/exams')
              ? '/exams/papers'
              : location.pathname.startsWith('/attendance/analysis')
                ? '/attendance/analysis'
                : location.pathname.startsWith('/attendance')
                  ? '/attendance/data'
                  : location.pathname.startsWith('/performance')
                    ? '/performance/assessments'
                    : location.pathname.startsWith('/ai-config-center')
                      ? '/ai-config-center/capabilities'
            : '/resume-screening/tasks';

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Header>
        <Menu
          mode="horizontal"
          theme="dark"
          selectedKeys={[selectedKey]}
          items={[
            { key: '/jobs', label: '岗位管理' },
            { key: '/talent-profiles/generate', label: 'AI人才画像' },
            { key: '/resume-screening/upload', label: '简历上传' },
            { key: '/resume-screening/list', label: '简历列表' },
            { key: '/resume-screening/tasks', label: 'AI筛选任务' },
            { key: '/interviews/plans', label: 'AI智能面试' },
            { key: '/exams/papers', label: 'AI智能笔试' },
            { key: '/attendance/data', label: 'AI智能考勤' },
            { key: '/attendance/analysis', label: '考勤分析看板' },
            { key: '/performance/assessments', label: 'AI智能考核' },
            { key: '/ai-config-center/capabilities', label: 'AI配置中心' },
          ]}
          onClick={(item) => navigate(item.key)}
        />
      </Header>
      <Content style={{ padding: 24 }}>
        <Routes>
          <Route path="/jobs" element={<JobListPage />} />
          <Route path="/jobs/:id" element={<JobDetailPage />} />

          <Route path="/talent-profiles/generate" element={<TalentProfileGeneratePage />} />
          <Route path="/talent-profiles/result/:versionId" element={<TalentProfileResultPage />} />
          <Route path="/talent-profiles/edit/:versionId" element={<TalentProfileEditConfirmPage />} />
          <Route path="/talent-profiles/history" element={<TalentProfileHistoryPage />} />

          <Route path="/resume-screening/upload" element={<ResumeUploadPage />} />
          <Route path="/resume-screening/list" element={<ResumeListPage />} />
          <Route path="/resume-screening/tasks" element={<ScreeningTaskCreatePage />} />
          <Route path="/resume-screening/results/:taskId" element={<ScreeningResultPage />} />

          <Route path="/interviews/plans" element={<InterviewPlanPage />} />
          <Route path="/interviews/plans/:planId" element={<InterviewDetailPage />} />

          <Route path="/exams/papers" element={<ExamPaperPage />} />
          <Route path="/exams/papers/:paperId" element={<ExamPaperDetailPage />} />

          <Route path="/attendance/data" element={<AttendanceDataPage />} />
          <Route path="/attendance/analysis" element={<AttendanceAnalysisPage />} />
          <Route path="/performance/assessments" element={<PerformanceAssessmentPage />} />
          <Route path="/ai-config-center/capabilities" element={<AiConfigCenterPage />} />

          <Route path="*" element={<JobListPage />} />
        </Routes>
      </Content>
    </Layout>
  );
}

export default App;
