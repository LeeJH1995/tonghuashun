package com.smartstock.controller;

import com.smartstock.domain.entity.Watchlist;
import com.smartstock.domain.vo.Result;
import com.smartstock.mapper.WatchlistMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/watchlist")
@CrossOrigin(origins = "*")
public class WatchlistController {
    
    @Autowired
    private WatchlistMapper watchlistMapper;
    
    /**
     * 获取自选股列表
     */
    @GetMapping
    public Result<List<Watchlist>> getWatchlist(
            @RequestParam(defaultValue = "默认分组") String group) {
        List<Watchlist> list = watchlistMapper.selectByGroup(group);
        return Result.success(list);
    }
    
    /**
     * 添加自选股
     */
    @PostMapping
    public Result<Void> addWatchlist(@RequestBody Watchlist watchlist) {
        watchlistMapper.insert(watchlist);
        return Result.success();
    }
    
    /**
     * 删除自选股
     */
    @DeleteMapping("/{id}")
    public Result<Void> removeWatchlist(@PathVariable Long id) {
        watchlistMapper.deleteById(id);
        return Result.success();
    }
}
