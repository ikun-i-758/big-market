package cn.bigproject.domain.Strategy.Service.raffle;

import cn.bigproject.domain.Strategy.Service.IRaffleStrategy;
import cn.bigproject.domain.Strategy.Service.armory.IStrategyDispatch;
import cn.bigproject.domain.Strategy.Service.rule.factory.DefaultLogicFactory;
import cn.bigproject.domain.Strategy.model.entity.RaffleAwardEntity;
import cn.bigproject.domain.Strategy.model.entity.RaffleFactorEntity;
import cn.bigproject.domain.Strategy.model.entity.RuleActionEntity;
import cn.bigproject.domain.Strategy.model.entity.StrategyEntity;
import cn.bigproject.domain.Strategy.model.vo.RuleLogicCheckTypeVO;
import cn.bigproject.domain.Strategy.repository.IStrategyRepository;
import cn.bigproject.types.enums.ResponseCode;
import cn.bigproject.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
/**
 * 模板方法设计模式
 * 定义了抽奖的通用流程，同时将具体规则检查逻辑留给子类实现
 */
//用模板模式定义抽奖算法流程类，子类实现具体的过滤规则
@Slf4j
public abstract class AbstractRaffleStrategy implements IRaffleStrategy {
    //用构造函数注入策略仓储服务、策略调度服务
    protected IStrategyRepository repository;
    protected IStrategyDispatch strategyDispatch;

    public AbstractRaffleStrategy(IStrategyRepository repository,IStrategyDispatch strategyDispatch){
        this.strategyDispatch=strategyDispatch;
        this.repository=repository;
    }
    //抽象过滤方法  由其子类实现具体方法   ...logic编译后为 String logic[]数组
    protected abstract RuleActionEntity <RuleActionEntity.RaffleBeforeEntity> doCheckRaffleBeforeLogic(RaffleFactorEntity raffleFactorEntity,String ...logic);

    //重写抽奖接口的具体抽奖方法
    @Override
    public RaffleAwardEntity performRaffle(RaffleFactorEntity raffleFactorEntity){
        //1,首先进行参数校验
        String userID = raffleFactorEntity.getUserId();
        Long strategyId = raffleFactorEntity.getStrategyId();
        if(strategyId==null||StringUtils.isBlank(userID)){
            //如果用户id或者策略id任意为空，则返回错误参数代码
            throw  new AppException(ResponseCode.ILLEGAL_PARAMETER.getCode(),ResponseCode.ILLEGAL_PARAMETER.getInfo());
        }

        //2.根据策略ID strategyId查询回策略实体StrategyEntity
        StrategyEntity strategyEntity = repository.queryStrategyEntityByStrategyId(strategyId);

        //3.抽奖前-规则过滤 首先针对黑名单策略，其次是策略权重，再次是普通抽奖
        RuleActionEntity<RuleActionEntity.RaffleBeforeEntity> ruleActionEntity = this.doCheckRaffleBeforeLogic(RaffleFactorEntity.builder().userId(userID).strategyId(strategyId).build(), strategyEntity.ruleModels());
        //4.判断返回的ruleActionEntity中的放行代码是被接管
        if(RuleLogicCheckTypeVO.TAKE_OVER.getCode().equals(ruleActionEntity.getCode())){
            //如果经过规则过滤返回后的规则行为实体的代码是受规则引擎影响，则判断是黑名单还是权重规则
            if(DefaultLogicFactory.LogicModel.RULE_BLACKLIST.getCode().equals(ruleActionEntity.getRuleModel())){
                //如果是黑名单规则返回固定奖品
                return RaffleAwardEntity.builder().awardId(ruleActionEntity.getData().getAwardId()).build();

            }else if(DefaultLogicFactory.LogicModel.RULE_WIGHT.getCode().equals(ruleActionEntity.getRuleModel())){
                //如果是权重规则 根据返回的信息进行抽奖
                RuleActionEntity.RaffleBeforeEntity raffleBeforeEntity = ruleActionEntity.getData();
                //取出奖品key值
                String ruleWeightValueKey = raffleBeforeEntity.getRuleWeightValueKey();
                //进行策略权重抽奖
                Integer awardID = strategyDispatch.getRandomAwardId(strategyId, ruleWeightValueKey);
                //注入奖品号，返回抽奖奖品实体
                return RaffleAwardEntity.builder().awardId(awardID).build();
            }
        }
        //5.放行，不受规则引擎制约，默认抽奖流程
        Integer awardId = strategyDispatch.getRandomAwardId(strategyId);
        return RaffleAwardEntity.builder().awardId(awardId).build();


    }


}
