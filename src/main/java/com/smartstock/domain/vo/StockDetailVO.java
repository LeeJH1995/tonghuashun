package com.smartstock.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StockDetailVO {
    
    private String code;
    
    private String name;
    
    private String industry;
    
    private String market;
    
    private BigDecimal currentPrice;
    
    private BigDecimal changePercent;
    
    private BigDecimal marketCap;
    
    private BigDecimal volume;
    
    private BigDecimal turnover;
}
