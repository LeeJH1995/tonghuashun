package com.smartstock.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("stock_basic")
public class StockBasic {
    
    @TableId(type = IdType.INPUT)
    private String code;
    
    private String name;
    
    private String industry;
    
    private String market;
    
    private LocalDate listDate;
    
    private LocalDateTime updatedAt;
}
