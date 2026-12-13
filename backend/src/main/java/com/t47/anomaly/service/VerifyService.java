package com.t47.anomaly.service;

import com.t47.anomaly.dto.VerifyDTO;
import com.t47.anomaly.vo.VerifyRecordVO;

/**
 * 人工核实服务。
 */
public interface VerifyService {

    /** 核实订单：CONFIRMED 确认异常 / FALSE_POSITIVE 误报 */
    void verify(Long orderId, VerifyDTO dto);

    /** 查询某订单的核实记录（未核实时返回 null） */
    VerifyRecordVO recordOf(Long orderId);
}
