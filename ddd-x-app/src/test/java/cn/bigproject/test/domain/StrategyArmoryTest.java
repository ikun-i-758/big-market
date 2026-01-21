package cn.bigproject.test.domain;

import cn.bigproject.domain.Strategy.Service.armory.IStrategyArmory;
import cn.bigproject.domain.Strategy.Service.armory.IStrategyDispatch;
import cn.bigproject.domain.Strategy.Service.armory.StrategyArmoryDispatch;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest
public class StrategyArmoryTest {

    @Resource
    private IStrategyArmory strategyArmory;

    @Resource
    private IStrategyDispatch strategyDispatch;

    @Test
    public void test_assembleLotteryStrategy(){
        boolean b = strategyArmory.assembleLotteryStrategy(10001L);
    }

    @Test
    public void test_getRandomAwardId() {
        log.info("测试结果：{} - 奖品ID值", strategyDispatch.getRandomAwardId(10001L));

    }

    @Test
    public void test_getRandomAwardId_ruleWeightValue() {
        log.info("测试结果：{} - 积分4000值", strategyDispatch.getRandomAwardId(10001L,"4000:102,103,104,105"));
        log.info("测试结果：{} - 积分5000值", strategyDispatch.getRandomAwardId(10001L,"5000:102,103,104,105,106,107"));
        log.info("测试结果：{} - 积分6000值", strategyDispatch.getRandomAwardId(10001L,"6000:102,103,104,105,106,107,108,109"));

    }

}
