package com.t47.anomaly.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.t47.anomaly.entity.OrderStatusLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 状态日志 Mapper。
 */
@Mapper
public interface OrderStatusLogMapper extends BaseMapper<OrderStatusLog> {
}
