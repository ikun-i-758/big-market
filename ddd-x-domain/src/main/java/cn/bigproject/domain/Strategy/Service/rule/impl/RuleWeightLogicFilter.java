package cn.bigproject.domain.Strategy.Service.rule.impl;

import cn.bigproject.domain.Strategy.Service.annotation.LogicStrategy;
import cn.bigproject.domain.Strategy.Service.rule.ILogicFilter;
import cn.bigproject.domain.Strategy.Service.rule.factory.DefaultLogicFactory;
import cn.bigproject.domain.Strategy.model.entity.RuleActionEntity;
import cn.bigproject.domain.Strategy.model.entity.RuleMatterEntity;
import cn.bigproject.domain.Strategy.model.vo.RuleLogicCheckTypeVO;
import cn.bigproject.domain.Strategy.repository.IStrategyRepository;
import cn.bigproject.types.common.Constants;
import lombok.extern.slf4j.Slf4j;
import org.dom4j.rule.Rule;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

@Slf4j
@Component
@LogicStrategy(logicMode = DefaultLogicFactory.LogicModel.RULE_WIGHT)
public class RuleWeightLogicFilter implements ILogicFilter<RuleActionEntity.RaffleBeforeEntity> {
    @Resource
    private IStrategyRepository repository;

    public Long userScore = 4500L;//模拟用户积分

    /**
     * 权重规则过滤；
     * 1. 权重规则格式；4000:102,103,104,105 5000:102,103,104,105,106,107 6000:102,103,104,105,106,107,108,109
     * 2. 解析数据格式；判断哪个范围符合用户的特定抽奖范围
     *
     * @param ruleMatterEntity 规则物料实体对象
     * @return 规则过滤结果
     */
    @Override
    public RuleActionEntity<RuleActionEntity.RaffleBeforeEntity> filter(RuleMatterEntity ruleMatterEntity) {
        log.info("规则过滤-权重范围 userId:{} strategyId:{} ruleModel:{}", ruleMatterEntity.getUserId(), ruleMatterEntity.getStrategyId(), ruleMatterEntity.getRuleModel());
        String userId = ruleMatterEntity.getUserId();
        Long strategyId = ruleMatterEntity.getStrategyId();
        //1,查询规则配置 返回4000:102,103,104,105 5000:102,103,104,105,106,107 6000:102,103,104,105,106,107
        String ruleValue = repository.queryStrategyRuleValue(ruleMatterEntity.getStrategyId(),ruleMatterEntity.getAwardId(), ruleMatterEntity.getRuleModel());

        //2,根据用户ID查询用户抽奖消耗的积分值，本次写为固定值，后续需要从数据库中查询
        Map<Long,String> analyticalValueGroup = getAnalyticalValue(ruleValue);

        if (null == analyticalValueGroup || analyticalValueGroup.isEmpty()) {
            return RuleActionEntity.<RuleActionEntity.RaffleBeforeEntity>builder()
                    .code(RuleLogicCheckTypeVO.ALLOW.getCode())
                    .info(RuleLogicCheckTypeVO.ALLOW.getInfo())
                    .build();
        }
        //3.取出积分Key值并排序
        List<Long> analyticalSortedKeys = new ArrayList<>(analyticalValueGroup.keySet());
        Collections.sort(analyticalSortedKeys,Collections.reverseOrder()); //倒序排序
        Long nextValue = analyticalSortedKeys.stream()
                .filter(key -> userScore >= key)
                .findFirst()
                .orElse(null);
        //积分值大于4000的情况
        if(nextValue!=null){
            return RuleActionEntity.<RuleActionEntity.RaffleBeforeEntity>builder()
                    .data(RuleActionEntity.RaffleBeforeEntity.builder()
                            .strategyId(strategyId)
                            .ruleWeightValueKey(analyticalValueGroup.get(nextValue))
                            .build())
                    .ruleModel(DefaultLogicFactory.LogicModel.RULE_WIGHT.getCode())
                    .code(RuleLogicCheckTypeVO.TAKE_OVER.getCode())
                    .info(RuleLogicCheckTypeVO.TAKE_OVER.getInfo())
                    .build();
        }
        //积分值小于4000  直接放行
        return RuleActionEntity.<RuleActionEntity.RaffleBeforeEntity>builder()
                .code(RuleLogicCheckTypeVO.ALLOW.getCode())
                .info(RuleLogicCheckTypeVO.ALLOW.getInfo())
                .build();


    }

    private Map<Long, String> getAnalyticalValue(String ruleValue) {
        //按空格切分成4000:102,103,104,105     5000:102,103,104,105,106,107     6000:102,103,104,105,106,107,108,109
        String[] ruleValueGroups = ruleValue.split(Constants.SPACE);
        HashMap<Long, String> ruleValueMap = new HashMap<>();

        for(String ruleValueKey:ruleValueGroups){
            if(ruleValueKey==null||ruleValueKey.isEmpty()) return ruleValueMap;
            //再次切分102,103,104,105  成102 103 104 105
            String[] parts = ruleValueKey.split(Constants.COLON);


            if (parts.length != 2) {
                throw new IllegalArgumentException("rule_weight rule_rule invalid input format" + ruleValueKey);
            }
            ruleValueMap.put(Long.parseLong(parts[0]), ruleValueKey);


        }

        return ruleValueMap;

    }
}
