package cn.bigproject.infrastructure.persistent.repository;


import cn.bigproject.domain.Strategy.model.entity.StrategyAwardEntity;
import cn.bigproject.domain.Strategy.model.entity.StrategyEntity;
import cn.bigproject.domain.Strategy.model.entity.StrategyRuleEntity;
import cn.bigproject.domain.Strategy.repository.IStrategyRepository;
import cn.bigproject.infrastructure.persistent.dao.IStrategyAwardDao;
import cn.bigproject.infrastructure.persistent.dao.IStrategyDao;
import cn.bigproject.infrastructure.persistent.dao.IStrategyRuleDao;
import cn.bigproject.infrastructure.persistent.po.Strategy;
import cn.bigproject.infrastructure.persistent.po.StrategyAward;
import cn.bigproject.infrastructure.persistent.po.StrategyRule;
import cn.bigproject.infrastructure.redis.IRedisService;
import cn.bigproject.types.common.Constants;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
@Repository
public class StrategyRepository implements IStrategyRepository {
    @Resource
    private IStrategyAwardDao strategyAwardDao;//操作策略奖品数据库
    @Resource
    private IRedisService redisService;// Redis 服务
    @Resource
    private IStrategyRuleDao strategyRuleDao;
    @Resource
    private IStrategyDao strategyDao;

    //查询策略奖品列表
    @Override
    public List<StrategyAwardEntity> queryStrategyAwardList(Long strategyId) {
        //拼接策略奖品缓存key
        String CacheKey= Constants.RedisKey.STRATEGY_AWARD_KEY+strategyId;
        //尝试从Redis缓存中获取数据
        List<StrategyAwardEntity> strategyAwardEntities = redisService.getValue(CacheKey);
        //缓存中有数据,直接返回
        if(strategyAwardEntities!=null&&!strategyAwardEntities.isEmpty()){
            return strategyAwardEntities;
        }
        //缓存中没有数据，从数据库中获取数据
        List<StrategyAward>  strategyAwards=strategyAwardDao.QueryStrategyAwardByStrategyId(strategyId);
        //
        strategyAwardEntities=new ArrayList<>(strategyAwards.size());//预设内存，避免频繁扩容
        //将从数据库中取出来的po集合转成 entity集合
        for(StrategyAward strategyAward:strategyAwards){
            StrategyAwardEntity strategyawardentity= StrategyAwardEntity.builder()
                    .strategyId(strategyAward.getStrategyId())
                    .awardId(strategyAward.getAwardId())
                    .awardCount(strategyAward.getAwardCount())
                    .awardCountSurplus(strategyAward.getAwardCountSurplus())
                    .awardRate(strategyAward.getAwardRate())
                    .build();
            strategyAwardEntities.add(strategyawardentity);

        }
        //写回redis缓存
        redisService.setValue(CacheKey,strategyAwardEntities);
        return strategyAwardEntities;
    }

    //存储策略奖品抽奖概率表
    @Override
    public void storeStrategyAwardSearchRateTable(String Key, Integer rateRange, Map<Integer, Integer> StrategyAwardSearchRateTable) {
        //1.存储抽奖策略概率范围值，如：1000用于生成1-1000之间的随机数
        redisService.setValue(Constants.RedisKey.STRATEGY_RATE_RANGE_KEY+Key,rateRange);
        //2.存储概率查找表
        Map<Integer, Integer> cacheRateTable = redisService.getMap(Constants.RedisKey.STRATEGY_RATE_TABLE_KEY + Key);
        cacheRateTable.putAll(StrategyAwardSearchRateTable);
    }

    //获取策略奖品抽奖概率范围值
    @Override
    public int getRateRang(Long strategyId) {
        return getRateRang(String.valueOf(strategyId));
    }

    @Override
    public int getRateRang(String key) {
        return redisService.getValue(Constants.RedisKey.STRATEGY_RATE_RANGE_KEY+key);
    }


    //获取策略奖品抽奖概率查找表
    @Override
    public Integer getStrategyAwardAssemble(String key, int rateKey) {
        return redisService.getFromMap(Constants.RedisKey.STRATEGY_RATE_TABLE_KEY + key, rateKey);
    }


    //查询策略信息
    @Override
    public StrategyEntity queryStrategyEntityByStrategyId(Long strategyId) {
        // 优先从缓存获取
        String cacheKey = Constants.RedisKey.STRATEGY_KEY + strategyId;
        StrategyEntity strategyEntity = redisService.getValue(cacheKey);
        if (null != strategyEntity) return strategyEntity;
        // 缓存中没有，从数据库获取
        Strategy strategy = strategyDao.queryStrategyByStrategyId(strategyId);
        StrategyEntity strategyentity= StrategyEntity.builder()
                .strategyId(strategy.getStrategyId())
                .strategyDesc(strategy.getStrategyDesc())
                .ruleModels(strategy.getRuleModels())
                .build();
        //存入缓存
        redisService.setValue(cacheKey,strategyentity);
        return strategyentity;
    }

    //查询策略规则权重信息
    @Override
    public StrategyRuleEntity queryStrategyRuleEntityByStrategyId(Long strategyId, String ruleModel) {
        //Mapper参数传递封装成 对象传递
        StrategyRule strategyRuleReq = new StrategyRule();
        strategyRuleReq.setStrategyId(strategyId);
        strategyRuleReq.setRuleModel(ruleModel);
        //查询
        StrategyRule strategyRuleRes = strategyRuleDao.queryStrategyRule(strategyRuleReq);
        //将po对象转换成实体对象
        return StrategyRuleEntity.builder()
                .strategyId(strategyRuleRes.getStrategyId())
                .awardId(strategyRuleRes.getAwardId())
                .ruleType(strategyRuleRes.getRuleType())
                .ruleModel(strategyRuleRes.getRuleModel())
                .ruleValue(strategyRuleRes.getRuleValue())
                .ruleDesc(strategyRuleRes.getRuleDesc())
                .build();

    }

    @Override
    public String queryStrategyRuleValue(Long strategyId, Integer awardId, String ruleModel) {
        StrategyRule strategyRule = new StrategyRule();
        strategyRule.setStrategyId(strategyId);
        strategyRule.setAwardId(awardId);
        strategyRule.setRuleModel(ruleModel);
        return strategyRuleDao.queryStrategyRuleValue(strategyRule);

    }
}
