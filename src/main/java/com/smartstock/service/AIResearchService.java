package com.smartstock.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.smartstock.client.TushareClient;
import com.smartstock.domain.entity.AIResearchReport;
import com.smartstock.domain.vo.AIResearchReportVO;
import com.smartstock.domain.vo.KLineVO;
import com.smartstock.domain.vo.StockDetailVO;
import com.smartstock.mapper.AIResearchReportMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class AIResearchService {
    
    @Autowired
    private ChatClient chatClient;
    
    @Autowired
    private TushareClient tushareClient;
    
    @Autowired
    private AIResearchReportMapper reportMapper;
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    private static final String CACHE_PREFIX = "ai:report:";
    private static final long CACHE_TTL_MINUTES = 30;
    
    /**
     * 分析股票（入口方法）
     */
    public AIResearchReportVO analyze(String stockCode, String customPrompt) {
        String cacheKey = CACHE_PREFIX + stockCode;
        
        // 1. 查 Redis 缓存
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            log.info("AI分析缓存命中: {}", stockCode);
            AIResearchReportVO vo = JSON.parseObject(cached, AIResearchReportVO.class);
            vo.setFromCache(true);
            return vo;
        }
        
        // 2. 实时获取数据
        StockDetailVO stockInfo = tushareClient.getStockBasic(stockCode);
        List<KLineVO> klines = tushareClient.getDailyKLine(stockCode, 30);
        
        // 3. 构建 Prompt
        String prompt = buildPrompt(stockInfo, klines, customPrompt);
        
        // 4. 调用 LLM
        log.info("开始AI分析: {}", stockCode);
        String response = callLLM(prompt);
        
        // 5. 解析结果
        AIResearchReportVO report = parseResponse(response, stockCode, stockInfo.getName());
        report.setFromCache(false);
        report.setGeneratedAt(LocalDateTime.now());
        
        // 6. 缓存结果
        redisTemplate.opsForValue().set(
            cacheKey,
            JSON.toJSONString(report),
            CACHE_TTL_MINUTES,
            TimeUnit.MINUTES
        );
        
        // 7. 异步持久化
        asyncSave(report, prompt, response);
        
        return report;
    }
    
    /**
     * 获取历史分析报告
     */
    public List<AIResearchReportVO> getHistory(String stockCode) {
        List<AIResearchReport> entities = reportMapper.selectRecentByStockCode(stockCode);
        return entities.stream().map(this::convertToVO).toList();
    }
    
    /**
     * 构建 Prompt
     */
    private String buildPrompt(StockDetailVO stock, List<KLineVO> klines, String customPrompt) {
        // 计算一些基础指标
        String klineSummary = summarizeKLines(klines);
        BigDecimal currentPrice = stock.getCurrentPrice();
        BigDecimal changePct = stock.getChangePercent();
        
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位资深的股票分析师，请对以下股票进行专业分析。\n\n");
        
        // 股票基本信息
        prompt.append("【股票信息】\n");
        prompt.append("股票代码: ").append(stock.getCode()).append("\n");
        prompt.append("股票名称: ").append(stock.getName()).append("\n");
        prompt.append("所属行业: ").append(stock.getIndustry()).append("\n");
        prompt.append("当前价格: ").append(currentPrice).append("元\n");
        prompt.append("涨跌幅: ").append(changePct).append("%\n\n");
        
        // 近期行情摘要
        prompt.append("【近30天行情概况】\n");
        prompt.append(klineSummary).append("\n\n");
        
        // 用户自定义问题
        if (customPrompt != null && !customPrompt.isEmpty()) {
            prompt.append("【用户关注问题】\n");
            prompt.append(customPrompt).append("\n\n");
        }
        
        // 分析任务要求
        prompt.append("【分析任务】\n");
        prompt.append("1. 分析近期走势和关键驱动因素\n");
        prompt.append("2. 总结利好因素（2-4条，具体说明）\n");
        prompt.append("3. 总结利空因素（2-4条，具体说明）\n");
        prompt.append("4. 给出情绪评分（1-10分，10分极度乐观）\n");
        prompt.append("5. 给出投资建议（看多/中性/看空）及核心理由\n\n");
        
        prompt.append("【输出格式】\n");
        prompt.append("请严格按照以下JSON格式输出，不要包含其他内容：\n");
        prompt.append("{\n");
        prompt.append("  \"summary\": \"近期走势分析摘要...\",\n");
        prompt.append("  \"positiveFactors\": [\"因素1\", \"因素2\"],\n");
        prompt.append("  \"negativeFactors\": [\"因素1\", \"因素2\"],\n");
        prompt.append("  \"sentimentScore\": 7,\n");
        prompt.append("  \"recommendation\": \"看多/中性/看空\",\n");
        prompt.append("  \"reason\": \"投资建议的核心理由...\"\n");
        prompt.append("}\n");
        
        return prompt.toString();
    }
    
    /**
     * 调用 LLM
     */
    private String callLLM(String prompt) {
        try {
            return chatClient.prompt()
                    .system("你是一位专业的A股分析师，擅长技术面和基本面分析。请客观、理性地分析，风险提示优先。分析仅供参考，不构成投资建议。")
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("LLM调用失败", e);
            throw new RuntimeException("AI分析服务暂时不可用，请稍后重试");
        }
    }
    
    /**
     * 解析 LLM 响应
     */
    private AIResearchReportVO parseResponse(String response, String stockCode, String stockName) {
        try {
            // 提取 JSON 部分
            String json = extractJson(response);
            JSONObject obj = JSON.parseObject(json);
            
            AIResearchReportVO vo = new AIResearchReportVO();
            vo.setStockCode(stockCode);
            vo.setStockName(stockName);
            vo.setSummary(obj.getString("summary"));
            vo.setPositiveFactors(parseStringArray(obj.getJSONArray("positiveFactors")));
            vo.setNegativeFactors(parseStringArray(obj.getJSONArray("negativeFactors")));
            vo.setSentimentScore(obj.getIntValue("sentimentScore", 5));
            vo.setRecommendation(obj.getString("recommendation"));
            vo.setReason(obj.getString("reason"));
            
            return vo;
            
        } catch (Exception e) {
            log.error("解析AI响应失败: {}", response, e);
            // 返回默认结构
            AIResearchReportVO vo = new AIResearchReportVO();
            vo.setStockCode(stockCode);
            vo.setStockName(stockName);
            vo.setSummary("AI分析结果解析失败，原始响应：" + response.substring(0, Math.min(100, response.length())));
            vo.setPositiveFactors(Arrays.asList("暂无数据"));
            vo.setNegativeFactors(Arrays.asList("暂无数据"));
            vo.setSentimentScore(5);
            vo.setRecommendation("中性");
            vo.setReason("分析结果解析异常，请稍后重试");
            return vo;
        }
    }
    
    /**
     * 异步保存到数据库
     */
    @Async
    public void asyncSave(AIResearchReportVO vo, String prompt, String response) {
        try {
            AIResearchReport entity = new AIResearchReport();
            entity.setStockCode(vo.getStockCode());
            entity.setSummary(vo.getSummary());
            entity.setPositiveFactors(JSON.toJSONString(vo.getPositiveFactors()));
            entity.setNegativeFactors(JSON.toJSONString(vo.getNegativeFactors()));
            entity.setSentimentScore(vo.getSentimentScore());
            entity.setRecommendation(vo.getRecommendation());
            entity.setReason(vo.getReason());
            entity.setRawPrompt(prompt);
            entity.setRawResponse(response);
            entity.setGeneratedAt(vo.getGeneratedAt());
            
            reportMapper.insert(entity);
            log.info("AI分析报告已保存: {}", vo.getStockCode());
        } catch (Exception e) {
            log.error("保存AI分析报告失败", e);
        }
    }
    
    /**
     * K线数据摘要
     */
    private String summarizeKLines(List<KLineVO> klines) {
        if (klines == null || klines.isEmpty()) {
            return "暂无数据";
        }
        
        KLineVO first = klines.get(0);
        KLineVO last = klines.get(klines.size() - 1);
        
        BigDecimal high = klines.stream()
                .map(KLineVO::getHigh)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        
        BigDecimal low = klines.stream()
                .map(KLineVO::getLow)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        
        BigDecimal change = last.getClose().subtract(first.getOpen());
        BigDecimal changePct = first.getOpen().compareTo(BigDecimal.ZERO) > 0
                ? change.divide(first.getOpen(), 4, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal("100"))
                : BigDecimal.ZERO;
        
        return String.format(
            "区间涨跌幅: %.2f%%, 最高价: %.2f, 最低价: %.2f, 最新价: %.2f",
            changePct, high, low, last.getClose()
        );
    }
    
    /**
     * 提取 JSON
     */
    private String extractJson(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }
    
    /**
     * 解析字符串数组
     */
    private List<String> parseStringArray(JSONArray array) {
        if (array == null) {
            return Arrays.asList("暂无数据");
        }
        return array.toJavaList(String.class);
    }
    
    /**
     * 实体转VO
     */
    private AIResearchReportVO convertToVO(AIResearchReport entity) {
        AIResearchReportVO vo = new AIResearchReportVO();
        vo.setId(entity.getId());
        vo.setStockCode(entity.getStockCode());
        vo.setSummary(entity.getSummary());
        vo.setPositiveFactors(JSON.parseArray(entity.getPositiveFactors(), String.class));
        vo.setNegativeFactors(JSON.parseArray(entity.getNegativeFactors(), String.class));
        vo.setSentimentScore(entity.getSentimentScore());
        vo.setRecommendation(entity.getRecommendation());
        vo.setReason(entity.getReason());
        vo.setGeneratedAt(entity.getGeneratedAt());
        vo.setFromCache(false);
        return vo;
    }
}
