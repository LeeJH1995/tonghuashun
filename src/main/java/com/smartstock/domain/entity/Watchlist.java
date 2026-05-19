package com.smartstock.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("watchlist")
public class Watchlist {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String stockCode;
    
    private String stockName;
    
    private String groupName;
    
    private LocalDateTime addedAt;
}
