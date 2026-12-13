package com.t47.anomaly.engine.rules;

import com.t47.anomaly.engine.AnomalyDetector;
import com.t47.anomaly.engine.DetectContext;
import com.t47.anomaly.engine.RuleHit;
import com.t47.anomaly.enums.RuleCode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * R5 订单逻辑异常：金额非正数或远超合理上限。
 */
@Component
public class LogicRule implements AnomalyDetector {

    private static final BigDecimal MAX = new BigDecimal("100000");

    @Override
    public RuleHit detect(DetectContext context) {
        BigDecimal amount = context.order().getAmount();
        if (amount == null) {
            return new RuleHit(RuleCode.R5_LOGIC, 95, "订单金额为空");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return new RuleHit(RuleCode.R5_LOGIC, 95, "订单金额非正数：" + amount);
        }
        if (amount.compareTo(MAX) > 0) {
            return new RuleHit(RuleCode.R5_LOGIC, 95, "订单金额超过合理上限 " + MAX + " 元：" + amount);
        }
        return null;
    }
}
