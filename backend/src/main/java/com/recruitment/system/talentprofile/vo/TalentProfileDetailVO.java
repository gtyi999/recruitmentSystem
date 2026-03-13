package com.recruitment.system.talentprofile.vo;

import lombok.Data;

import java.util.List;

@Data
public class TalentProfileDetailVO {

    private Long profileId;
    private Long jobId;
    private String profileStatus;
    private Integer latestVersionNo;
    private Integer confirmedVersionNo;
    private String latestSummary;
    private TalentProfileVersionVO latestVersion;
    private TalentProfileVersionVO confirmedVersion;
    private List<TalentProfileVersionVO> versionList;
}
