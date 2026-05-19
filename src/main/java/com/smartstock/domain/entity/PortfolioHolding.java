package com.smartstock.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("portfolio_holding")
public class PortfolioHolding {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String stockCode;
    
    private String stockName;
    
    private Integer quantity;
    
    private BigDecimal avgCost;
    
    private BigDecimal currentPrice;
    
    private BigDecimal totalValue;
    
    private BigDecimal profitLoss;
    
    private BigDecimal profitLossPct;
    
    private LocalDateTime updatedAt;
}
