package com.recruitment.system.interview.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "ai_interview_answer")
public class InterviewAnswerEntity extends BaseTenantAuditEntity {

    @Column(name = "plan_id", nullable = false)
    private Long planId;

    @Column(name = "question_id", nullable = false)
    private Long questionId;

    @Column(name = "question_text_snapshot", nullable = false, columnDefinition = "TEXT")
    private String questionTextSnapshot;

    @Column(name = "candidate_answer", columnDefinition = "LONGTEXT")
    private String candidateAnswer;

    @Column(name = "interviewer_note", columnDefinition = "TEXT")
    private String interviewerNote;

    @Column(name = "answered_at")
    private LocalDateTime answeredAt;
}
