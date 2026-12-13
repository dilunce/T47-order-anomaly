package com.t47.anomaly.engine.rules;

import com.t47.anomaly.engine.AnomalyDetector;
import com.t47.anomaly.engine.DetectContext;
import com.t47.anomaly.engine.RuleHit;
import com.t47.anomaly.enums.RuleCode;
import org.springframework.stereotype.Component;

/**
 * R3 下单频率异常：10 分钟内超过 5 笔。
 */
@Component
public class FrequencyRule implements AnomalyDetector {

    private static final long WINDOW_LIMIT = 5;

    @Override
    public RuleHit detect(DetectContext context) {
        long count = context.countIn10Min();
        if (count <= WINDOW_LIMIT) {
            return null;
        }
        int score = Math.min(85, 60 + (int) (count - WINDOW_LIMIT) * 5);
        return new RuleHit(RuleCode.R3_FREQUENCY, score,
                "该用户 10 分钟内连续下单 " + count + " 笔");
    }
}
