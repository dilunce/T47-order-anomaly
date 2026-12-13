package com.t47.anomaly.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.t47.anomaly.entity.OrderVerifyRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 核实记录 Mapper。
 */
@Mapper
public interface OrderVerifyRecordMapper extends BaseMapper<OrderVerifyRecord> {

    @Select("SELECT COUNT(*) FROM order_verify_record WHERE result = #{result}")
    long countByResult(@Param("result") String result);
}
