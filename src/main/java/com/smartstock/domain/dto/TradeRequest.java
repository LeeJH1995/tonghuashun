package com.smartstock.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TradeRequest {
    
    @NotBlank(message = "股票代码不能为空")
    private String stockCode;
    
    @Positive(message = "数量必须大于0")
    private Integer quantity;
    
    @Positive(message = "价格必须大于0")
    private BigDecimal price;
}
