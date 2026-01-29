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
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
@Slf4j
@Component
@LogicStrategy(logicMode = DefaultLogicFactory.LogicModel.RULE_BLACKLIST)  // 指定逻辑模式 rule_blacklist 工厂会将其注册到 logicFilterMap 中，key为 "rule_blacklist"
public class RuleBackListLogicFilter implements ILogicFilter<RuleActionEntity.RaffleBeforeEntity> {
    @Resource
    private  IStrategyRepository repository;//注入仓储服务


    //重写过滤器接口方法
    @Override
    public RuleActionEntity<RuleActionEntity.RaffleBeforeEntity> filter(RuleMatterEntity ruleMatterEntity){
        log.info("规则过滤-黑名单 userId:{} strategy:{} ruleModel:{}",ruleMatterEntity.getUserId(),ruleMatterEntity.getStrategyId(),ruleMatterEntity.getRuleModel());

        String userId = ruleMatterEntity.getUserId();
        //1.查询规则配置 返回如：100:user001,user002,user003
        String ruleValue = repository.queryStrategyRuleValue(ruleMatterEntity.getStrategyId(),ruleMatterEntity.getAwardId(),ruleMatterEntity.getRuleModel());
        //按“：”切分成100    user001,user002,user003
        String[] splitRuleValue = ruleValue.split(Constants.COLON);
        //awardId=100
        Integer awardId = Integer.parseInt(splitRuleValue[0]);
        //user001 user002 user003
        String[] userBlackIds = splitRuleValue[1].split(Constants.SPLIT);
        for(String userBlackId:userBlackIds){
            if(userId.equals(userBlackId)){
                //如果是黑名单用户 记录拦截码并记录策略ID和奖品ID
                //<RuleActionEntity.RaffleBeforeEntity>builder()是RuleActionEntity类的静态泛型方法
                return RuleActionEntity.<RuleActionEntity.RaffleBeforeEntity>builder()
                        .ruleModel(DefaultLogicFactory.LogicModel.RULE_BLACKLIST.getCode())
                        .data(RuleActionEntity.RaffleBeforeEntity.builder()
                                .strategyId(ruleMatterEntity.getStrategyId())
                                .awardId(awardId)
                                .build())
                        .code(RuleLogicCheckTypeVO.TAKE_OVER.getCode())
                        .info(RuleLogicCheckTypeVO.ALLOW.getCode())
                        .build();
            }
        }

        //非黑名单用户  记录放行码 直接放行
        return RuleActionEntity.<RuleActionEntity.RaffleBeforeEntity>builder()
                .code(RuleLogicCheckTypeVO.ALLOW.getCode())
                .info(RuleLogicCheckTypeVO.ALLOW.getInfo())
                .build();
    }
}
