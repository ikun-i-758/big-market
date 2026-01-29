package cn.bigproject.domain.Strategy.Service.annotation;

import cn.bigproject.domain.Strategy.Service.rule.factory.DefaultLogicFactory;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @author Fuzhengwei bugstack.cn @小傅哥
 * @description 策略自定义枚举
 * @create 2023-12-31 11:29
 */
@Target({ElementType.TYPE})//ElementType.TYPE表示这个注解只能用于类、接口、枚举等类型声明上，不能用于方法、字段等
@Retention(RetentionPolicy.RUNTIME)//表示该注解在运行时仍然可用，可以通过反射获取到
public @interface LogicStrategy {
//当使用@LogicStrategy注解时，必须提供一个logicMode属性，该属性的值必须是DefaultLogicFactory.LogicModel枚举类型的一个值
    DefaultLogicFactory.LogicModel logicMode();//注解的方法声明，实际上是定义了一个注解属性


}

