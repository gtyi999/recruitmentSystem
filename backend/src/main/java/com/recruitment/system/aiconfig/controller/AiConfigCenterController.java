package com.recruitment.system.aiconfig.controller;

import com.recruitment.system.aiconfig.dto.AiCallLogQueryRequest;
import com.recruitment.system.aiconfig.dto.AiCapabilityConfigSaveRequest;
import com.recruitment.system.aiconfig.service.AiConfigCenterService;
import com.recruitment.system.aiconfig.vo.AiCallLogVO;
import com.recruitment.system.aiconfig.vo.AiCapabilityConfigVO;
import com.recruitment.system.aiconfig.vo.AiCapabilityConfigVersionVO;
import com.recruitment.system.common.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/ai/config-center")
public class AiConfigCenterController {

    private final AiConfigCenterService service;

    public AiConfigCenterController(AiConfigCenterService service) {
        this.service = service;
    }

    @PostMapping("/capabilities")
    public ApiResponse<AiCapabilityConfigVO> createConfig(@Valid @RequestBody AiCapabilityConfigSaveRequest request) {
        return ApiResponse.success(service.createConfig(request));
    }

    @PutMapping("/capabilities/{configId}")
    public ApiResponse<AiCapabilityConfigVO> updateConfig(@PathVariable Long configId,
                                                          @Valid @RequestBody AiCapabilityConfigSaveRequest request) {
        return ApiResponse.success(service.updateConfig(configId, request));
    }

    @GetMapping("/capabilities")
    public ApiResponse<List<AiCapabilityConfigVO>> listConfigs() {
        return ApiResponse.success(service.listConfigs());
    }

    @GetMapping("/capabilities/{configId}")
    public ApiResponse<AiCapabilityConfigVO> getConfig(@PathVariable Long configId) {
        return ApiResponse.success(service.getConfig(configId));
    }

    @GetMapping("/capabilities/{configId}/versions")
    public ApiResponse<List<AiCapabilityConfigVersionVO>> listVersions(@PathVariable Long configId) {
        return ApiResponse.success(service.listVersions(configId));
    }

    @PostMapping("/capabilities/{configId}/rollback")
    public ApiResponse<AiCapabilityConfigVO> rollback(@PathVariable Long configId,
                                                      @RequestParam Integer versionNo) {
        return ApiResponse.success(service.rollback(configId, versionNo));
    }

    @GetMapping("/logs")
    public ApiResponse<List<AiCallLogVO>> queryLogs(AiCallLogQueryRequest request) {
        return ApiResponse.success(service.queryLogs(request));
    }
}

