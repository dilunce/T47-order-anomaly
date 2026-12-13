package com.t47.anomaly.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.t47.anomaly.entity.AiAnomalyResult;
import com.t47.anomaly.vo.RuleStatVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * AI 标注结果 Mapper。
 */
@Mapper
public interface AiAnomalyResultMapper extends BaseMapper<AiAnomalyResult> {

    /**
     * 按规则分组统计命中次数与平均分（聚合查询）。
     */
    @Select("""
            SELECT rule_code, rule_name, COUNT(*) AS hit_count, ROUND(AVG(score), 1) AS avg_score
            FROM ai_anomaly_result
            GROUP BY rule_code, rule_name
            ORDER BY hit_count DESC
            """)
    List<RuleStatVO> selectRuleStats();
}
