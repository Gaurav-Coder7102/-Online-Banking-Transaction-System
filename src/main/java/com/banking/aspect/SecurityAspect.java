package com.banking.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

/**
 * SecurityAspect — Challenge Requirement 5
 *
 * Another Aspect demonstrating that multiple Aspects can be active.
 *
 * Rule:
 *   If a transfer amount is greater than 50,000,
 *   generate a "High Value Transaction Alert" BEFORE execution.
 */
@Aspect
@Component
public class SecurityAspect {

    /**
     * Pointcut: matches transfer() method in AccountServiceImpl.
     * Extracts the amount argument (the 3rd argument, index 2).
     * args(fromAcc, toAcc, amount)
     */
    @Before(value = "execution(* com.banking.service.AccountServiceImpl.transfer(..)) && args(fromAcc, toAcc, amount)", argNames = "joinPoint,fromAcc,toAcc,amount")
    public void checkHighValueTransfer(JoinPoint joinPoint, Long fromAcc, Long toAcc, Double amount) {
        if (amount > 50000) {
            System.out.println("  🚨  [SecurityAspect] HIGH VALUE TRANSACTION ALERT!");
            System.out.println("  🚨  Transfer of ₹" + amount + " requested from Account " + fromAcc + " to Account " + toAcc);
            System.out.println("  🚨  Monitoring this transaction closely...");
        }
    }
}
