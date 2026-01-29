package cn.bigproject.domain.Strategy.Service.armory;
/*策略装配库，复制初始化策略计算*/
public interface IStrategyArmory {

    //1.装配抽奖策略
    boolean assembleLotteryStrategy(Long strategyId);

    //2.

    Integer getRandomAwardId(Long strategyId);
}
