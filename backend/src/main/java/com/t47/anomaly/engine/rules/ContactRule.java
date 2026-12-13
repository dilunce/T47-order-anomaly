package com.t47.anomaly.engine.rules;

import com.t47.anomaly.engine.AnomalyDetector;
import com.t47.anomaly.engine.DetectContext;
import com.t47.anomaly.engine.RuleHit;
import com.t47.anomaly.enums.RuleCode;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * R4 收货信息不一致：收货电话与账号注册电话不同（模拟"设备/联系人异常"）。
 */
@Component
public class ContactRule implements AnomalyDetector {

    @Override
    public RuleHit detect(DetectContext context) {
        String registered = context.registeredPhone();
        String receiver = context.order().getReceiverPhone();
        if (StringUtils.hasText(registered) && StringUtils.hasText(receiver)
                && !registered.equals(receiver)) {
            return new RuleHit(RuleCode.R4_CONTACT, 70,
                    "收货电话与账号注册电话不一致，疑似代下单或信息异常");
        }
        return null;
    }
}
