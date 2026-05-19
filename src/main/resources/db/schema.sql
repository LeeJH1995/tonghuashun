-- 同花顺 AI 炒股投研平台 - 数据库表结构
-- Spring Boot 启动时自动执行

-- 1. 股票基础信息表
CREATE TABLE IF NOT EXISTS stock_basic (
    code VARCHAR(10) PRIMARY KEY COMMENT '股票代码',
    name VARCHAR(50) NOT NULL COMMENT '股票名称',
    industry VARCHAR(50) COMMENT '所属行业',
    market VARCHAR(10) COMMENT '市场:SH/SZ',
    list_date DATE COMMENT '上市日期',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='股票基础信息';

-- 2. AI 投研报告表（核心表）
CREATE TABLE IF NOT EXISTS ai_research_report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stock_code VARCHAR(10) NOT NULL COMMENT '股票代码',
    summary TEXT COMMENT '走势分析摘要',
    positive_factors JSON COMMENT '利好因素JSON数组',
    negative_factors JSON COMMENT '利空因素JSON数组',
    sentiment_score TINYINT COMMENT '情绪评分1-10',
    recommendation VARCHAR(10) COMMENT '看多/中性/看空',
    reason TEXT COMMENT '推荐理由',
    raw_prompt TEXT COMMENT '原始Prompt（调试用）',
    raw_response TEXT COMMENT 'AI原始响应',
    generated_at DATETIME COMMENT '生成时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_stock_time (stock_code, generated_at),
    INDEX idx_created (created_at)
) ENGINE=InnoDB COMMENT='AI投研分析报告';

-- 3. 模拟持仓表
CREATE TABLE IF NOT EXISTS portfolio_holding (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stock_code VARCHAR(10) NOT NULL COMMENT '股票代码',
    stock_name VARCHAR(50) COMMENT '股票名称',
    quantity INT NOT NULL DEFAULT 0 COMMENT '持仓数量',
    avg_cost DECIMAL(10,3) NOT NULL DEFAULT 0 COMMENT '平均成本',
    current_price DECIMAL(10,3) COMMENT '当前价格',
    total_value DECIMAL(15,3) COMMENT '总市值',
    profit_loss DECIMAL(15,3) COMMENT '盈亏金额',
    profit_loss_pct DECIMAL(5,2) COMMENT '盈亏比例',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_stock (stock_code)
) ENGINE=InnoDB COMMENT='模拟持仓';

-- 4. 交易记录表
CREATE TABLE IF NOT EXISTS trade_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stock_code VARCHAR(10) NOT NULL COMMENT '股票代码',
    stock_name VARCHAR(50) COMMENT '股票名称',
    trade_type TINYINT COMMENT '1买入 2卖出',
    quantity INT NOT NULL COMMENT '交易数量',
    price DECIMAL(10,3) NOT NULL COMMENT '交易价格',
    total_amount DECIMAL(15,3) NOT NULL COMMENT '总金额',
    trade_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '交易时间',
    INDEX idx_stock_time (stock_code, trade_time),
    INDEX idx_trade_time (trade_time)
) ENGINE=InnoDB COMMENT='交易记录';

-- 5. 自选股表
CREATE TABLE IF NOT EXISTS watchlist (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    stock_code VARCHAR(10) NOT NULL COMMENT '股票代码',
    stock_name VARCHAR(50) COMMENT '股票名称',
    group_name VARCHAR(30) DEFAULT '默认分组' COMMENT '分组名称',
    added_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
    UNIQUE KEY uk_stock_group (stock_code, group_name)
) ENGINE=InnoDB COMMENT='自选股';

-- 6. 系统配置表
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(50) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    description VARCHAR(200) COMMENT '配置说明',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='系统配置';
