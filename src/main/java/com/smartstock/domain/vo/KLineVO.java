package com.smartstock.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class KLineVO {
    
    private String time;  // yyyy-MM-dd
    
    private BigDecimal open;
    
    private BigDecimal high;
    
    private BigDecimal low;
    
    private BigDecimal close;
    
    private Long volume;
}
