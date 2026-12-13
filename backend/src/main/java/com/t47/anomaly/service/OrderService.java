package com.t47.anomaly.service;

import com.t47.anomaly.common.PageResult;
import com.t47.anomaly.dto.OrderCreateDTO;
import com.t47.anomaly.dto.OrderQueryDTO;
import com.t47.anomaly.dto.OrderUpdateDTO;
import com.t47.anomaly.vo.OrderDetailVO;
import com.t47.anomaly.vo.OrderVO;
import com.t47.anomaly.vo.StatusLogVO;

import java.util.List;

/**
 * 订单服务。
 */
public interface OrderService {

    /** 创建订单（状态 CREATED） */
    OrderVO create(OrderCreateDTO dto);

    /** 多条件分页查询（客户只能看到自己的） */
    PageResult<OrderVO> page(OrderQueryDTO query);

    /** 查询我的订单 */
    PageResult<OrderVO> my(OrderQueryDTO query);

    /** 订单详情（多表关联 + 明细） */
    OrderDetailVO detail(Long id);

    /** 客户取消订单 */
    void cancel(Long id);

    /** 修改订单（仅 CREATED，仅本人） */
    OrderVO update(Long id, OrderUpdateDTO dto);

    /** 订单状态日志 */
    List<StatusLogVO> logs(Long id);
}
