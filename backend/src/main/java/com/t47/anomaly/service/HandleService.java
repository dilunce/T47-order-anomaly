package com.t47.anomaly.service;

import com.t47.anomaly.dto.CloseDTO;
import com.t47.anomaly.dto.HandleDTO;
import com.t47.anomaly.vo.HandleRecordVO;

import java.util.List;

/**
 * 订单处理与关闭服务。
 */
public interface HandleService {

    /** 处理订单（退款 / 拦截 / 放行），CONFIRMED → PROCESSED */
    void handle(Long orderId, HandleDTO dto);

    /** 关闭订单：PROCESSED / DISMISSED → CLOSED */
    void close(Long orderId, CloseDTO dto);

    /** 处理记录 */
    List<HandleRecordVO> records(Long orderId);
}
