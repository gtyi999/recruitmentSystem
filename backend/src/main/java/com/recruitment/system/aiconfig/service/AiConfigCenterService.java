package com.recruitment.system.aiconfig.service;

import com.recruitment.system.aiconfig.dto.AiCallLogQueryRequest;
import com.recruitment.system.aiconfig.dto.AiCapabilityConfigSaveRequest;
import com.recruitment.system.aiconfig.vo.AiCallLogVO;
import com.recruitment.system.aiconfig.vo.AiCapabilityConfigVO;
import com.recruitment.system.aiconfig.vo.AiCapabilityConfigVersionVO;

import java.util.List;

public interface AiConfigCenterService {

    AiCapabilityConfigVO createConfig(AiCapabilityConfigSaveRequest request);

    AiCapabilityConfigVO updateConfig(Long configId, AiCapabilityConfigSaveRequest request);

    List<AiCapabilityConfigVO> listConfigs();

    AiCapabilityConfigVO getConfig(Long configId);

    List<AiCapabilityConfigVersionVO> listVersions(Long configId);

    AiCapabilityConfigVO rollback(Long configId, Integer versionNo);

    List<AiCallLogVO> queryLogs(AiCallLogQueryRequest request);
}

