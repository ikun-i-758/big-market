package cn.bigproject.domain.Strategy.Service.rule.factory;

import cn.bigproject.domain.Strategy.Service.annotation.LogicStrategy;
import cn.bigproject.domain.Strategy.Service.rule.ILogicFilter;
import cn.bigproject.domain.Strategy.model.entity.RuleActionEntity;
import com.alibaba.fastjson2.util.AnnotationUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Fuzhengwei bugstack.cn @小傅哥
 * @description 规则工厂
 * @create 2023-12-31 11:23
 */
@Service
public class DefaultLogicFactory {
    /**
     * 存储所有规则过滤器的映射表
     * Key: 规则模式编码（如rule_weight、rule_blacklist）
     * Value: 对应的规则过滤器实现
     * 使用ConcurrentHashMap保证线程安全
     * 使用?的原因是在工厂初始化阶段，我们不关心具体的泛型类型，只需要统一存储所有规则过滤器。等到使用时，再通过openLogicFilter()方法进行适当的类型转换。
     */
    public Map<String, ILogicFilter<?>> logicFilterMap = new ConcurrentHashMap<>();
    /**
     * 构造函数 - 通过Spring自动注入所有ILogicFilter实现类
     * 初始化时扫描并注册所有带LogicStrategy注解的规则过滤器
     * @param logicFilters Spring容器中所有实现ILogicFilter接口的Bean
     */
    public DefaultLogicFactory(List<ILogicFilter<?>> logicFilters) {
        // 遍历所有注入的逻辑过滤器
        logicFilters.forEach(logic -> {
            // 通过反射获取类上的LogicStrategy注解
            //.getClass()返回对象的实际运行时类型            .class 返回编译时指定的类类型，不考虑继承
            //在指定类上查找并返回指定类型的注解实例
            LogicStrategy strategy = AnnotationUtils.findAnnotation(logic.getClass(), LogicStrategy.class);
            if (null != strategy) {
                // 将过滤器按照注解中定义的逻辑模式编码注册到映射表中
                //  strategy.logicMode()：a. 从logic类的注解数据中获取"logicMode"属性值
                //                          b. 将属性值"RULE_WIGHT"转换为LogicModel.RULE_WIGHT枚举实例
                //                          c. 返回枚举实例
                // 直接调用枚举实例的方法.getCode() 返回 "rule_weight"
                logicFilterMap.put(strategy.logicMode().getCode(), logic);
            }
        });
    }
    /**
     * 获取所有已注册的规则过滤器
     * @param <T> 泛型参数，必须是RuleActionEntity.RaffleEntity的子类型
     * @return 规则过滤器映射表，Key为规则模式编码，Value为对应的过滤器实现
     * @note 使用类型转换以适应不同的泛型类型，调用方需要确保类型安全
     */
    public <T extends RuleActionEntity.RaffleEntity> Map<String, ILogicFilter<T>> openLogicFilter() {
        return (Map<String, ILogicFilter<T>>) (Map<?, ?>) logicFilterMap;
    }
    /**
     * 逻辑模式枚举 - 定义系统支持的规则类型
     */
    @Getter
    @AllArgsConstructor
    public enum LogicModel {
        // 权重
        RULE_WIGHT("rule_weight","【抽奖前规则】根据抽奖权重返回可抽奖范围KEY"),
        RULE_BLACKLIST("rule_blacklist","【抽奖前规则】黑名单规则过滤，命中黑名单则直接返回"),

        ;

        private final String code;//(规则编码）
        private final String info;//(规则描述)

    }

}

