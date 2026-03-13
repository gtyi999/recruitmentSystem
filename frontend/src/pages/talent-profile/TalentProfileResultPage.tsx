import { Button, Card, Descriptions, Space, Spin, Tag, message } from 'antd';
import { useEffect, useState } from 'react';
import { useNavigate, useParams, useSearchParams } from 'react-router-dom';
import { getTalentProfileVersion } from '../../api/talentProfile';
import { TalentProfileVersion } from '../../types/talentProfile';

function TalentProfileResultPage() {
  const { versionId } = useParams();
  const [search] = useSearchParams();
  const jobId = search.get('jobId');
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [version, setVersion] = useState<TalentProfileVersion>();

  useEffect(() => {
    if (!versionId) {
      return;
    }
    const load = async () => {
      setLoading(true);
      try {
        setVersion(await getTalentProfileVersion(Number(versionId)));
      } catch (error) {
        message.error((error as Error).message || '加载画像结果失败');
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [versionId]);

  return (
    <Spin spinning={loading}>
      <Space direction="vertical" style={{ width: '100%' }} size={16}>
        <Space>
          <Button onClick={() => navigate('/talent-profiles/generate')}>返回生成页</Button>
          <Button type="primary" onClick={() => navigate(`/talent-profiles/edit/${versionId}`)}>
            编辑并确认
          </Button>
          {jobId && <Button onClick={() => navigate(`/talent-profiles/history?jobId=${jobId}`)}>查看历史版本</Button>}
          {version?.versionStatus === 'CONFIRMED' ? <Tag color="success">已确认</Tag> : <Tag color="warning">草稿</Tag>}
        </Space>

        <Card title={`画像版本 V${version?.versionNo || '-'}`}>
          <Descriptions bordered column={1}>
            <Descriptions.Item label="目标岗位">{version?.profileContent.targetPosition}</Descriptions.Item>
            <Descriptions.Item label="学历要求">{version?.profileContent.educationRequirement}</Descriptions.Item>
            <Descriptions.Item label="专业要求">{version?.profileContent.majorRequirement}</Descriptions.Item>
            <Descriptions.Item label="工作年限要求">{version?.profileContent.workYearsRequirement}</Descriptions.Item>
            <Descriptions.Item label="行业背景要求">{version?.profileContent.industryBackgroundRequirement}</Descriptions.Item>
            <Descriptions.Item label="项目经验要求">{version?.profileContent.projectExperienceRequirement}</Descriptions.Item>
            <Descriptions.Item label="核心技能要求">{version?.profileContent.coreSkills?.join('、')}</Descriptions.Item>
            <Descriptions.Item label="加分项">{version?.profileContent.plusItems?.join('、')}</Descriptions.Item>
            <Descriptions.Item label="一票否决项">{version?.profileContent.vetoItems?.join('、')}</Descriptions.Item>
            <Descriptions.Item label="软素质要求">{version?.profileContent.softSkills?.join('、')}</Descriptions.Item>
            <Descriptions.Item label="管理经验要求">{version?.profileContent.managementExperienceRequirement}</Descriptions.Item>
            <Descriptions.Item label="语言能力要求">{version?.profileContent.languageRequirement}</Descriptions.Item>
            <Descriptions.Item label="证书要求">{version?.profileContent.certificateRequirement?.join('、')}</Descriptions.Item>
            <Descriptions.Item label="候选人标签">{version?.profileContent.candidateTags?.join('、')}</Descriptions.Item>
            <Descriptions.Item label="画像总结">{version?.profileContent.profileSummary}</Descriptions.Item>
            <Descriptions.Item label="推荐优先级说明">{version?.profileContent.priorityReasoning}</Descriptions.Item>
          </Descriptions>
        </Card>
      </Space>
    </Spin>
  );
}

export default TalentProfileResultPage;
