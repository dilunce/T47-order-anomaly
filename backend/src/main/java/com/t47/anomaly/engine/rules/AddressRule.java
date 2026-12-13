package com.t47.anomaly.engine.rules;

import com.t47.anomaly.engine.AnomalyDetector;
import com.t47.anomaly.engine.DetectContext;
import com.t47.anomaly.engine.RuleHit;
import com.t47.anomaly.enums.RuleCode;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * R2 收货地址异常：地址过短、与历史常用地址不一致、或包含测试关键词。
 */
@Component
public class AddressRule implements AnomalyDetector {

    @Override
    public RuleHit detect(DetectContext context) {
        String address = context.order().getReceiverAddress();
        if (!StringUtils.hasText(address)) {
            return new RuleHit(RuleCode.R2_ADDRESS, 75, "收货地址为空");
        }
        if (address.contains("测试")) {
            return new RuleHit(RuleCode.R2_ADDRESS, 80, "收货地址包含测试关键词：" + address);
        }
        if (address.length() < 8) {
            return new RuleHit(RuleCode.R2_ADDRESS, 70, "收货地址过短，可能不完整：" + address);
        }
        String common = context.commonAddress();
        if (StringUtils.hasText(common) && !common.equals(address)) {
            return new RuleHit(RuleCode.R2_ADDRESS, 65, "收货地址与用户常用地址不一致");
        }
        return null;
    }
}
