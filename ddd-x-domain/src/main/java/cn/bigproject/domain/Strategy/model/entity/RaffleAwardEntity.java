package cn.bigproject.domain.Strategy.model.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * ：抽奖奖品实体
 * ：统一不同策略、不同规则下的抽奖结果格式
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RaffleAwardEntity {
    /** 策略ID*/
    private Long strategyId;
    /** 奖品ID*/
    private Integer awardId;
    /** 奖品对接标识 每一个都是一个对应的发奖策略*/
    private String awardKey;
    /** 奖品配置信息*/
    private String awardConfig;
    /** 奖品描述信息*/
    private String awardDesc;


}

