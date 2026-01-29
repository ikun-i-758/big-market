package cn.bigproject.domain.Strategy.model.entity;

import cn.bigproject.domain.Strategy.model.vo.RuleLogicCheckTypeVO;
import lombok.*;
/**这是一个嵌套类：
 * 相关类被组织在同一个命名空间下
 * 避免全局命名空间污染
 * 语义更加清晰：RaffleBeforeEntity 明确属于 RuleActionEntity 的一部分
 * 作为规则处理器的标准化输出 封装规则决策结果及附加信息 实现责任链的决策控制点 统一不同规则的决策表达方式
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RuleActionEntity<T extends RuleActionEntity.RaffleEntity> {

    private String code = RuleLogicCheckTypeVO.ALLOW.getCode();
    private String info = RuleLogicCheckTypeVO.ALLOW.getInfo();
    private String ruleModel;
    private T data;

    static public class RaffleEntity {

    }// 静态嵌套类（基类）

    // 抽奖之前
    @EqualsAndHashCode(callSuper = true)//callSuper = true：指示Lombok在生成这些方法时，先调用父类的equals和hashCode方法，再处理当前类的字段
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    static public class RaffleBeforeEntity extends RaffleEntity {
        /**
         * 策略ID
         */
        private Long strategyId;

        /**
         * 权重值Key；用于抽奖时可以选择权重抽奖。 如102,103,104,105
         */
        private String ruleWeightValueKey;

        /**
         * 奖品ID；
         */
        private Integer awardId;
    }// 静态嵌套类（子类）

    // 抽奖之中
    static public class RaffleCenterEntity extends RaffleEntity {

    }// 静态嵌套类（子类）

    // 抽奖之后
    static public class RaffleAfterEntity extends RaffleEntity {

    }// 静态嵌套类（子类）

}

