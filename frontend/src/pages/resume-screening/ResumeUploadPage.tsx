import { Button, Card, Col, Form, Input, InputNumber, Row, Space, message } from 'antd';
import { useState } from 'react';
import { uploadResume } from '../../api/resumeScreening';
import { ResumeUploadRequest } from '../../types/resumeScreening';

function ResumeUploadPage() {
  const [form] = Form.useForm<ResumeUploadRequest>();
  const [loading, setLoading] = useState(false);

  const onSubmit = async () => {
    const values = await form.validateFields();
    setLoading(true);
    try {
      const result = await uploadResume(values);
      message.success(`上传成功，候选人ID=${result.candidateId}`);
      form.resetFields();
    } catch (error) {
      message.error((error as Error).message || '上传失败');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Card title="候选人简历上传">
      <Form form={form} layout="vertical">
        <Row gutter={16}>
          <Col span={8}><Form.Item name="candidateName" label="候选人姓名" rules={[{ required: true }]}><Input /></Form.Item></Col>
          <Col span={8}><Form.Item name="gender" label="性别"><Input /></Form.Item></Col>
          <Col span={8}><Form.Item name="phone" label="手机号"><Input /></Form.Item></Col>
        </Row>

        <Row gutter={16}>
          <Col span={8}><Form.Item name="email" label="邮箱"><Input /></Form.Item></Col>
          <Col span={8}><Form.Item name="sourceChannel" label="来源渠道"><Input /></Form.Item></Col>
          <Col span={8}><Form.Item name="highestEducation" label="最高学历"><Input /></Form.Item></Col>
        </Row>

        <Row gutter={16}>
          <Col span={8}><Form.Item name="currentCompany" label="当前公司"><Input /></Form.Item></Col>
          <Col span={8}><Form.Item name="currentTitle" label="当前职位"><Input /></Form.Item></Col>
          <Col span={8}><Form.Item name="totalWorkYears" label="工作年限"><InputNumber min={0} style={{ width: '100%' }} /></Form.Item></Col>
        </Row>

        <Row gutter={16}>
          <Col span={10}><Form.Item name="fileName" label="附件文件名" rules={[{ required: true }]}><Input /></Form.Item></Col>
          <Col span={6}><Form.Item name="fileType" label="附件类型" rules={[{ required: true }]}><Input placeholder="pdf/doc/docx" /></Form.Item></Col>
          <Col span={8}><Form.Item name="fileUrl" label="附件URL(可选)"><Input /></Form.Item></Col>
        </Row>

        <Form.Item name="fileSize" label="附件大小(Byte)"><InputNumber min={0} style={{ width: '100%' }} /></Form.Item>

        <Form.Item name="rawResumeText" label="简历原文" rules={[{ required: true }]}>
          <Input.TextArea rows={10} placeholder="粘贴候选人简历文本" />
        </Form.Item>

        <Space>
          <Button type="primary" loading={loading} onClick={onSubmit}>上传并入库</Button>
          <Button onClick={() => form.resetFields()}>重置</Button>
        </Space>
      </Form>
    </Card>
  );
}

export default ResumeUploadPage;
