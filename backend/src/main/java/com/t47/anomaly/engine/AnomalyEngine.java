package com.t47.anomaly.engine;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * 规则引擎：依次执行所有检测器，收集命中结果，取最高分作为综合分。
 *
 * <p>这样设计的好处：新增规则只需新增一个 @Component，不用改这里。</p>
 */
@Component
public class AnomalyEngine {

    private final List<AnomalyDetector> detectors;

    public AnomalyEngine(List<AnomalyDetector> detectors) {
        this.detectors = detectors;
    }

    public List<RuleHit> detect(DetectContext context) {
        return detectors.stream()
                .map(detector -> detector.detect(context))
                .filter(Objects::nonNull)
                .toList();
    }

    /** 综合分 = 命中规则里的最高分 */
    public static int totalScore(List<RuleHit> hits) {
        return hits.stream().mapToInt(RuleHit::score).max().orElse(0);
    }
}
