package com.smartstock.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AIAnalyzeRequest {
    
    @NotBlank(message = "股票代码不能为空")
    private String stockCode;
    
    private String customPrompt;
}
