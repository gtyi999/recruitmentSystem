import { Button, Card, Descriptions, Space, Spin, Tag, Typography, message } from 'antd';
import { useEffect, useMemo, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { getJobDetail } from '../../api/job';
import { JobDetail } from '../../types/job';

const { Title } = Typography;

function JobDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [detail, setDetail] = useState<JobDetail>();

  useEffect(() => {
    if (!id) {
      return;
    }
    const load = async () => {
      setLoading(true);
      try {
        const result = await getJobDetail(Number(id));
        setDetail(result);
      } catch (error) {
        message.error((error as Error).message || '加载岗位详情失败');
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [id]);

  const statusTag = useMemo(() => {
    if (!detail) {
      return null;
    }
    if (detail.status === 'ONLINE') {
      return <Tag color="success">上线</Tag>;
    }
    if (detail.status === 'OFFLINE') {
      return <Tag color="warning">下线</Tag>;
    }
    if (detail.status === 'CLOSED') {
      return <Tag color="error">关闭</Tag>;
    }
    return <Tag>草稿</Tag>;
  }, [detail]);

  return (
    <Spin spinning={loading}>
      <Space direction="vertical" style={{ width: '100%' }} size={16}>
        <Space>
          <Button onClick={() => navigate('/jobs')}>返回列表</Button>
          {statusTag}
        </Space>

        <Card>
          <Title level={5}>岗位基础信息</Title>
          <Descriptions column={2} bordered>
            <Descriptions.Item label="岗位编码">{detail?.jobCode}</Descriptions.Item>
            <Descriptions.Item label="岗位名称">{detail?.jobName}</Descriptions.Item>
            <Descriptions.Item label="部门">{detail?.department}</Descriptions.Item>
            <Descriptions.Item label="用工类型">{detail?.employmentType}</Descriptions.Item>
            <Descriptions.Item label="工作地点">{detail?.workLocation}</Descriptions.Item>
            <Descriptions.Item label="编制人数">{detail?.headcount}</Descriptions.Item>
            <Descriptions.Item label="负责人ID">{detail?.ownerUserId}</Descriptions.Item>
            <Descriptions.Item label="招聘负责人">{detail?.ownerUserName}</Descriptions.Item>
            <Descriptions.Item label="关闭原因" span={2}>{detail?.closeReason || '-'}</Descriptions.Item>
          </Descriptions>
        </Card>

        <Card>
          <Title level={5}>岗位要求</Title>
          <Descriptions column={2} bordered>
            <Descriptions.Item label="学历要求">{detail?.requirement?.educationRequirement || '-'}</Descriptions.Item>
            <Descriptions.Item label="专业要求">{detail?.requirement?.majorRequirement || '-'}</Descriptions.Item>
            <Descriptions.Item label="经验要求">
              {detail?.requirement ? `${detail.requirement.experienceMinYears} - ${detail.requirement.experienceMaxYears} 年` : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="薪资范围">
              {detail?.requirement ? `${detail.requirement.salaryMin} - ${detail.requirement.salaryMax} ${detail.requirement.salaryCurrency}` : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="技能要求" span={2}>
              {detail?.requirement?.skillRequirements?.length
                ? detail.requirement.skillRequirements.join('、')
                : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="证书要求" span={2}>
              {detail?.requirement?.certificateRequirements?.length
                ? detail.requirement.certificateRequirements.join('、')
                : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="软素质要求" span={2}>
              {detail?.requirement?.softSkillRequirements?.length
                ? detail.requirement.softSkillRequirements.join('、')
                : '-'}
            </Descriptions.Item>
            <Descriptions.Item label="备注" span={2}>{detail?.requirement?.remark || '-'}</Descriptions.Item>
          </Descriptions>
        </Card>
      </Space>
    </Spin>
  );
}

export default JobDetailPage;
