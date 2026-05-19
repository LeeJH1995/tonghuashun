package com.smartstock.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class AIResearchReportVO {
    
    private Long id;
    
    private String stockCode;
    
    private String stockName;
    
    private String summary;
    
    private List<String> positiveFactors;
    
    private List<String> negativeFactors;
    
    private Integer sentimentScore;  // 1-10
    
    private String recommendation;  // 看多/中性/看空
    
    private String reason;
    
    private LocalDateTime generatedAt;
    
    private Boolean fromCache;
}
