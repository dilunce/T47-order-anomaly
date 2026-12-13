package com.t47.anomaly.engine.rules;

import com.t47.anomaly.engine.AnomalyDetector;
import com.t47.anomaly.engine.DetectContext;
import com.t47.anomaly.engine.RuleHit;
import com.t47.anomaly.enums.RuleCode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * R1 金额异常：单笔金额超过阈值，或超过该用户历史均值的 3 倍。
 */
@Component
public class AmountRule implements AnomalyDetector {

    private static final BigDecimal THRESHOLD = new BigDecimal("5000");

    @Override
    public RuleHit detect(DetectContext context) {
        BigDecimal amount = context.order().getAmount();
        if (amount == null) {
            return null;
        }

        if (amount.compareTo(THRESHOLD) > 0) {
            int extra = amount.subtract(THRESHOLD).divide(new BigDecimal("500"), 0, java.math.RoundingMode.DOWN).intValue();
            int score = Math.min(95, 60 + extra);
            return new RuleHit(RuleCode.R1_AMOUNT, score,
                    "订单金额 " + amount + " 元，超过风险阈值 " + THRESHOLD + " 元");
        }

        BigDecimal avg = context.avgAmount();
        if (avg != null && avg.compareTo(BigDecimal.ZERO) > 0
                && amount.compareTo(avg.multiply(new BigDecimal("3"))) > 0) {
            return new RuleHit(RuleCode.R1_AMOUNT, 70,
                    "订单金额 " + amount + " 元，超过该用户历史均值 " + avg.setScale(2, java.math.RoundingMode.HALF_UP) + " 元的 3 倍");
        }
        return null;
    }
}
