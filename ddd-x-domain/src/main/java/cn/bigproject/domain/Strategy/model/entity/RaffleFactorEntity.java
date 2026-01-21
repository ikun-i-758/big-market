package cn.bigproject.domain.Strategy.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 抽奖因子实体
 * 作为抽奖请求的原始输入参数
 * 作为责任链中传递的上下文载体
 * 将分散的抽奖参数封装为统一对象，降低方法参数数量
 * RaffleFactorEntity (原始输入)
 *        ↓
 * RuleMatterEntity (规则处理器输入)
 *        ↓
 * RuleActionEntity (规则处理器输出)
 *        ↓
 * RaffleAwardEntity (最终结果)
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RaffleFactorEntity {

    /** 用户ID */
    private String userId;
    /** 策略ID */
    private Long strategyId;

}

