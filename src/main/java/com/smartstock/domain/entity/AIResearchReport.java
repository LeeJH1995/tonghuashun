package com.smartstock.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_research_report")
public class AIResearchReport {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String stockCode;
    
    private String summary;
    
    private String positiveFactors;
    
    private String negativeFactors;
    
    private Integer sentimentScore;
    
    private String recommendation;
    
    private String reason;
    
    private String rawPrompt;
    
    private String rawResponse;
    
    private LocalDateTime generatedAt;
    
    private LocalDateTime createdAt;
}
