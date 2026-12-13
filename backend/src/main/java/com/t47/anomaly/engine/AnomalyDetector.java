package com.t47.anomaly.engine;

/**
 * 异常检测器接口（策略模式）。
 *
 * <p>每个实现类是一条规则；将来换成真实模型时，
 * 新增一个实现类即可，Service 和数据库结构都不用改。</p>
 */
public interface AnomalyDetector {

    /** 命中返回 RuleHit，不命中返回 null */
    RuleHit detect(DetectContext context);
}
