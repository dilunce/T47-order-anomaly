package com.t47.anomaly.vo;

import lombok.Data;

import java.util.List;

@Data
public class OrderDetailVO {

    private OrderVO order;

    private List<AnomalyVO> anomalies;

    private VerifyRecordVO verify;

    private List<HandleRecordVO> handles;

    private List<StatusLogVO> logs;
}
