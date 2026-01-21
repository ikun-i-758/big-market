package cn.bigproject.domain.Strategy.Service.raffle;

import cn.bigproject.domain.Strategy.Service.armory.IStrategyArmory;
import cn.bigproject.domain.Strategy.Service.armory.IStrategyDispatch;
import cn.bigproject.domain.Strategy.Service.rule.ILogicFilter;
import cn.bigproject.domain.Strategy.Service.rule.factory.DefaultLogicFactory;
import cn.bigproject.domain.Strategy.model.entity.RaffleFactorEntity;
import cn.bigproject.domain.Strategy.model.entity.RuleActionEntity;
import cn.bigproject.domain.Strategy.model.entity.RuleMatterEntity;
import cn.bigproject.domain.Strategy.model.vo.RuleLogicCheckTypeVO;
import cn.bigproject.domain.Strategy.repository.IStrategyRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.dom4j.rule.Rule;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DefaultRaffleStrategy extends AbstractRaffleStrategy{
    @Resource
    private DefaultLogicFactory logicFactory;//注入工厂

    //父类无无参构造器，必须显式调用带参构造器
    //确保父类依赖正确初始化，避免空指针异常
    public DefaultRaffleStrategy(IStrategyRepository repository, IStrategyDispatch strategyDispatch){
        super(repository,strategyDispatch);
    }
    @Override//重写父类中规则过滤函数
    protected RuleActionEntity<RuleActionEntity.RaffleBeforeEntity> doCheckRaffleBeforeLogic(RaffleFactorEntity raffleFactorEntity, String... logics) {
        //注入规则过滤器组
        Map<String, ILogicFilter<RuleActionEntity.RaffleBeforeEntity>> logicFilterGroup = logicFactory.openLogicFilter();
        //黑名单规则优先过滤
        String ruleBlackList = Arrays.stream(logics)
                .filter(str -> str.contains(DefaultLogicFactory.LogicModel.RULE_BLACKLIST.getCode()))
                .findFirst()
                .orElse(null);
        if(StringUtils.isNoneBlank(ruleBlackList)){
            //获取黑名单过滤器
            ILogicFilter<RuleActionEntity.RaffleBeforeEntity> logicFilter = logicFilterGroup.get(DefaultLogicFactory.LogicModel.RULE_BLACKLIST.getCode());
            RuleMatterEntity ruleMatterEntity = new RuleMatterEntity();
            ruleMatterEntity.setUserId(raffleFactorEntity.getUserId());
            ruleMatterEntity.setAwardId(ruleMatterEntity.getAwardId());
            ruleMatterEntity.setStrategyId(raffleFactorEntity.getStrategyId());
            ruleMatterEntity.setRuleModel(DefaultLogicFactory.LogicModel.RULE_BLACKLIST.getCode());
            //执行过滤
            RuleActionEntity<RuleActionEntity.RaffleBeforeEntity> ruleActionEntity = logicFilter.filter(ruleMatterEntity);
            //若黑名单执行结果是不放行
            if(!RuleLogicCheckTypeVO.ALLOW.getCode().equals(ruleActionEntity.getCode())){
                //此链在这中断
                return ruleActionEntity;
            }


        }
        //剩下的就是顺序执行权重策略抽奖、和普通抽奖
        List<String> ruleList = Arrays.stream(logics)
                .filter(s -> !s.equals(DefaultLogicFactory.LogicModel.RULE_BLACKLIST.getCode()))
                .collect(Collectors.toList());

        RuleActionEntity<RuleActionEntity.RaffleBeforeEntity> ruleActionEntity = null;

        for(String ruleModel:ruleList){
            ILogicFilter<RuleActionEntity.RaffleBeforeEntity> logicFilter = logicFilterGroup.get(ruleModel);
            //构建规则物料实体放入过滤器
            RuleMatterEntity ruleMatterEntity = new RuleMatterEntity();
            ruleMatterEntity.setUserId(raffleFactorEntity.getUserId());
            ruleMatterEntity.setStrategyId(raffleFactorEntity.getStrategyId());
            ruleMatterEntity.setRuleModel(ruleModel);
            ruleMatterEntity.setAwardId(ruleMatterEntity.getAwardId());

            ruleActionEntity = logicFilter.filter(ruleMatterEntity);
            //非放行结果 则顺序过滤
            log.info("抽奖前规则过滤 userId: {} ruleModel: {} code: {} info: {}", raffleFactorEntity.getUserId(), ruleModel, ruleActionEntity.getCode(), ruleActionEntity.getInfo());
            //不放行，此链在此中断
            if (!RuleLogicCheckTypeVO.ALLOW.getCode().equals(ruleActionEntity.getCode())) {
                return ruleActionEntity;}
        }
        //不受规则引擎约束
        return ruleActionEntity;
    }

}
