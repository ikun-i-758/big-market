package cn.bigproject.domain.Strategy.Service.armory;

/*策略抽奖调度*/
public interface IStrategyDispatch {

    /**
    * 获取抽奖策略的随机结果
    * */
    Integer getRandomAwardId(Long strategyId);

    Integer getRandomAwardId(Long strategyId,String ruleWeight);
}
