package com.bf.aspect;

import com.bf.annotation.AutoFill;
import com.bf.constant.AutoFillConstant;
import com.bf.context.BaseContext;
import com.bf.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import nonapi.io.github.classgraph.utils.Join;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.aspectj.lang.reflect.MethodSignature;

import java.time.LocalDateTime;


@Slf4j
@Aspect
@Component
public class AutofillAspect
{
    /**
     * 切入点
     */
    //           锁定mapper包下的所有方法，方法参数是Insert和Update  锁定插入和修改方法
    @Pointcut("execution(* com.bf.mapper.*.*(..)) && @annotation(com.bf.annotation.AutoFill)")
    public void autoFillPointCut(){}
    /*
    前置通知进行公共字段的赋值
     */
    @Before("autoFillPointCut()")
    public void autoFill(JoinPoint joinPoint)
    {
        log.info("开始进行数据填充");
        //获取到当前被拦截的方法上的数据库操作类型 就是插入还是修改
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();//获取方法签名
        AutoFill autofill = signature.getMethod().getAnnotation(AutoFill.class);//获取方法上的注解对象
        OperationType operationType = autofill.value();
        //获取到当前被拦截的方法的参数 -- 实体对象
        //约定：实体对象作为参数传递到mapper方法中且是第一个参数
        Object[] args = joinPoint.getArgs();//获取方法参数

        if(args==null || args.length==0)
        {
            return;
        }
        Object entity = args[0];
        //准备赋值数据
        LocalDateTime now = LocalDateTime.now();
        Long currentId = BaseContext.getCurrentId();
        if(operationType == OperationType.INSERT)
        {
            try {
                //为四个属性赋值
                entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME,LocalDateTime.class).invoke(entity,now);
                entity.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_USER,Long.class).invoke(entity,currentId);
                entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME,LocalDateTime.class).invoke(entity,now);
                entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER,Long.class).invoke(entity,currentId);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (operationType ==OperationType.UPDATE) {
            try {
                //为两个属性赋值
                entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME,LocalDateTime.class).invoke(entity,now);
                entity.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER,Long.class).invoke(entity,currentId);
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
        //根据当前不同的操作类型，为对应属性赋值 通过反射赋值
    }

}
