package cn.bigproject.domain.Strategy.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Builder注解作用：创建对象时，可以指定参数，也可以不指定参数，也可以指定部分参数
 *
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class StrategyAwardEntity {
    /**抽奖策略ID*/
    private Long strategyId;
    /**奖品ID - 内部流转使用*/
    private Integer awardId;
    /**奖品库存总量*/
    private Integer awardCount;
    /**奖品库存剩余*/
    private Integer awardCountSurplus;
    /**奖品中奖概率*/
    private BigDecimal awardRate;
}
