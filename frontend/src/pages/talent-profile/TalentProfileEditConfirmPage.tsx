import { Button, Card, Form, Input, Select, Space, Spin, message } from 'antd';
import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { confirmTalentProfile, getTalentProfileVersion, updateTalentProfileDraft } from '../../api/talentProfile';
import { TalentProfileContent } from '../../types/talentProfile';

function TalentProfileEditConfirmPage() {
  const { versionId } = useParams();
  const [form] = Form.useForm<TalentProfileContent>();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!versionId) {
      return;
    }
    const load = async () => {
      setLoading(true);
      try {
        const version = await getTalentProfileVersion(Number(versionId));
        form.setFieldsValue(version.profileContent);
      } catch (error) {
        message.error((error as Error).message || '加载画像失败');
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [form, versionId]);

  const onSaveDraft = async () => {
    if (!versionId) {
      return;
    }
    const values = await form.validateFields();
    setLoading(true);
    try {
      await updateTalentProfileDraft(Number(versionId), values);
      message.success('草稿已保存');
    } catch (error) {
      message.error((error as Error).message || '保存草稿失败');
    } finally {
      setLoading(false);
    }
  };

  const onConfirm = async () => {
    if (!versionId) {
      return;
    }
    const values = await form.validateFields();
    setLoading(true);
    try {
      await confirmTalentProfile(Number(versionId), {
        profileContent: values,
        confirmRemark: 'HR确认通过',
        usedForResumeScreening: true,
        usedForAiInterview: true,
        usedForAiExam: true,
      });
      message.success('画像版本确认成功');
      navigate(`/talent-profiles/result/${versionId}`);
    } catch (error) {
      message.error((error as Error).message || '确认失败');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Spin spinning={loading}>
      <Card title="编辑并确认人才画像">
        <Form form={form} layout="vertical">
          <Form.Item name="targetPosition" label="目标岗位" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="educationRequirement" label="学历要求" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="majorRequirement" label="专业要求" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="workYearsRequirement" label="工作年限要求" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="industryBackgroundRequirement" label="行业背景要求" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="projectExperienceRequirement" label="项目经验要求" rules={[{ required: true }]}><Input.TextArea rows={2} /></Form.Item>
          <Form.Item name="coreSkills" label="核心技能要求" rules={[{ required: true }]}><Select mode="tags" /></Form.Item>
          <Form.Item name="plusItems" label="加分项" rules={[{ required: true }]}><Select mode="tags" /></Form.Item>
          <Form.Item name="vetoItems" label="一票否决项" rules={[{ required: true }]}><Select mode="tags" /></Form.Item>
          <Form.Item name="softSkills" label="软素质要求" rules={[{ required: true }]}><Select mode="tags" /></Form.Item>
          <Form.Item name="managementExperienceRequirement" label="管理经验要求" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="languageRequirement" label="语言能力要求" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="certificateRequirement" label="证书要求" rules={[{ required: true }]}><Select mode="tags" /></Form.Item>
          <Form.Item name="candidateTags" label="候选人标签" rules={[{ required: true }]}><Select mode="tags" /></Form.Item>
          <Form.Item name="profileSummary" label="画像总结" rules={[{ required: true }]}><Input.TextArea rows={3} /></Form.Item>
          <Form.Item name="priorityReasoning" label="推荐优先级说明" rules={[{ required: true }]}><Input.TextArea rows={3} /></Form.Item>

          <Form.Item>
            <Space>
              <Button onClick={() => navigate(-1)}>返回</Button>
              <Button onClick={onSaveDraft}>保存草稿</Button>
              <Button type="primary" onClick={onConfirm}>确认版本</Button>
            </Space>
          </Form.Item>
        </Form>
      </Card>
    </Spin>
  );
}

export default TalentProfileEditConfirmPage;
