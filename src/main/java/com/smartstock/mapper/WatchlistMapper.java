package com.smartstock.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartstock.domain.entity.Watchlist;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WatchlistMapper extends BaseMapper<Watchlist> {
    
    @Select("SELECT * FROM watchlist WHERE group_name = #{groupName} ORDER BY added_at DESC")
    List<Watchlist> selectByGroup(@Param("groupName") String groupName);
}
