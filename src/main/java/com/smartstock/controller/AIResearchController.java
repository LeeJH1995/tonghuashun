package com.smartstock.controller;

import com.smartstock.domain.dto.AIAnalyzeRequest;
import com.smartstock.domain.vo.AIResearchReportVO;
import com.smartstock.domain.vo.Result;
import com.smartstock.service.AIResearchService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AIResearchController {
    
    @Autowired
    private AIResearchService aiResearchService;
    
    /**
     * 分析股票
     */
    @PostMapping("/analyze")
    public Result<AIResearchReportVO> analyzeStock(@RequestBody @Valid AIAnalyzeRequest request) {
        AIResearchReportVO report = aiResearchService.analyze(
            request.getStockCode(),
            request.getCustomPrompt()
        );
        return Result.success(report);
    }
    
    /**
     * 获取历史分析报告
     */
    @GetMapping("/reports/{stockCode}")
    public Result<List<AIResearchReportVO>> getReportHistory(@PathVariable String stockCode) {
        List<AIResearchReportVO> history = aiResearchService.getHistory(stockCode);
        return Result.success(history);
    }
}
