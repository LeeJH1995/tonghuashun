package com.smartstock.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("trade_record")
public class TradeRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String stockCode;
    
    private String stockName;
    
    private Integer tradeType;  // 1: buy, 2: sell
    
    private Integer quantity;
    
    private BigDecimal price;
    
    private BigDecimal totalAmount;
    
    private LocalDateTime tradeTime;
}
