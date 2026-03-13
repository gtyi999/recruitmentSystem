package com.recruitment.system.talentprofile.controller;

import com.recruitment.system.common.api.ApiResponse;
import com.recruitment.system.talentprofile.dto.TalentProfileConfirmRequest;
import com.recruitment.system.talentprofile.dto.TalentProfileDraftUpdateRequest;
import com.recruitment.system.talentprofile.dto.TalentProfileGenerateRequest;
import com.recruitment.system.talentprofile.service.TalentProfileConfirmationService;
import com.recruitment.system.talentprofile.service.TalentProfileGenerationService;
import com.recruitment.system.talentprofile.service.TalentProfileQueryService;
import com.recruitment.system.talentprofile.vo.TalentProfileDetailVO;
import com.recruitment.system.talentprofile.vo.TalentProfileGenerationVO;
import com.recruitment.system.talentprofile.vo.TalentProfileVersionVO;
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
@RequestMapping("/api/v1/ai/talent-profiles")
public class TalentProfileController {

    private final TalentProfileGenerationService generationService;
    private final TalentProfileConfirmationService confirmationService;
    private final TalentProfileQueryService queryService;

    public TalentProfileController(TalentProfileGenerationService generationService,
                                   TalentProfileConfirmationService confirmationService,
                                   TalentProfileQueryService queryService) {
        this.generationService = generationService;
        this.confirmationService = confirmationService;
        this.queryService = queryService;
    }

    @PostMapping("/generate")
    public ApiResponse<TalentProfileGenerationVO> generate(@Valid @RequestBody TalentProfileGenerateRequest request) {
        return ApiResponse.success(generationService.generate(request));
    }

    @PutMapping("/versions/{versionId}/draft")
    public ApiResponse<TalentProfileVersionVO> updateDraft(@PathVariable Long versionId,
                                                           @Valid @RequestBody TalentProfileDraftUpdateRequest request) {
        return ApiResponse.success(confirmationService.updateDraft(versionId, request));
    }

    @PutMapping("/versions/{versionId}/confirm")
    public ApiResponse<TalentProfileVersionVO> confirm(@PathVariable Long versionId,
                                                       @Valid @RequestBody TalentProfileConfirmRequest request) {
        return ApiResponse.success(confirmationService.confirm(versionId, request));
    }

    @GetMapping("/jobs/{jobId}")
    public ApiResponse<TalentProfileDetailVO> getByJob(@PathVariable Long jobId) {
        return ApiResponse.success(queryService.getByJobId(jobId));
    }

    @GetMapping("/jobs/{jobId}/versions")
    public ApiResponse<List<TalentProfileVersionVO>> listVersions(@PathVariable Long jobId) {
        return ApiResponse.success(queryService.listVersions(jobId));
    }

    @GetMapping("/versions/{versionId}")
    public ApiResponse<TalentProfileVersionVO> getVersion(@PathVariable Long versionId) {
        return ApiResponse.success(queryService.getVersion(versionId));
    }

    @GetMapping("/confirmed")
    public ApiResponse<TalentProfileVersionVO> getConfirmed(@RequestParam Long jobId) {
        return ApiResponse.success(queryService.getConfirmedVersion(jobId));
    }
}
