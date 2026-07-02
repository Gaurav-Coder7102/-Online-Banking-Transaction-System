package com.banking.aspect;

import com.banking.annotation.AdminOperation;
import com.banking.annotation.TrackTransaction;
import com.banking.service.AuditService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * BankingAspect — Spring AOP Aspect
 *
 * AOP Concept:
 *   @Aspect marks this class as an Aspect.
 *   @Component makes it a Spring-managed bean (IoC).
 *
 * This aspect automatically intercepts all AccountService methods
 * WITHOUT modifying any business code.
 *
 * Advice Summary:
 * ┌──────────────────┬────────────────────────────────────────────────────┐
 * │ Advice Type      │ What It Does                                       │
 * ├──────────────────┼────────────────────────────────────────────────────┤
 * │ @Before          │ Prints "Method Started: methodName()"              │
 * │ @Before          │ Prints "Sensitive Operation Detected" (@Admin)     │
 * │ @After           │ Prints "Method Finished: methodName()"             │
 * │ @AfterReturning  │ Prints success message + stores audit log          │
 * │ @AfterThrowing   │ Prints failure reason                              │
 * │ @Around          │ Measures execution time (@TrackTransaction only)   │
 * └──────────────────┴────────────────────────────────────────────────────┘
 */
@Aspect
@Component
public class BankingAspect {

    // ─── Constructor Injection (IoC) ───────────────────────────────────────────

    private final AuditService auditService;

    /**
     * Spring injects AuditService via constructor.
     * This demonstrates IoC even inside the Aspect class.
     */
    public BankingAspect(AuditService auditService) {
        this.auditService = auditService;
    }

    // ─── Pointcut Definitions ──────────────────────────────────────────────────

    /**
     * Pointcut: matches ALL methods in AccountServiceImpl.
     * Used by Before, After, AfterReturning, AfterThrowing advice.
     */
    @Pointcut("execution(* com.banking.service.AccountServiceImpl.*(..))")
    public void allServiceMethods() {}

    /**
     * Pointcut: matches methods annotated with @TrackTransaction.
     * Used by Around advice for execution time measurement.
     * Challenge Requirement 1: Only tracks annotated methods.
     */
    @Pointcut("@annotation(com.banking.annotation.TrackTransaction)")
    public void trackTransactionMethods() {}

    /**
     * Pointcut: matches methods annotated with @AdminOperation.
     * Used by Before advice for sensitive operation alert.
     * Challenge Requirement 2: Only fires for @AdminOperation methods.
     */
    @Pointcut("@annotation(com.banking.annotation.AdminOperation)")
    public void adminOperationMethods() {}

    // ─── Before Advice ─────────────────────────────────────────────────────────

    /**
     * BEFORE ADVICE — Fires before every AccountService method.
     * Prints: "Method Started: deposit()"
     */
    @Before("allServiceMethods()")
    public void logMethodStart(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("  [Before Advice] Method Started: " + methodName + "()");
        System.out.println("╚══════════════════════════════════════════════╝");
    }

    /**
     * BEFORE ADVICE — Challenge Requirement 2: @AdminOperation
     * Fires before methods annotated with @AdminOperation.
     * Prints: "⚠ Sensitive Operation Detected"
     */
    @Before("adminOperationMethods()")
    public void sensitiveOperationAlert(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        System.out.println("  ⚠  [Admin Advice] Sensitive Operation Detected!");
        System.out.println("  ⚠  Method: " + methodName + "() requires admin-level authorization.");
    }

    // ─── After Advice ──────────────────────────────────────────────────────────

    /**
     * AFTER ADVICE — Fires after every AccountService method (success OR failure).
     * Prints: "Method Finished: deposit()"
     */
    @After("allServiceMethods()")
    public void logMethodEnd(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        System.out.println("  [After Advice] Method Finished: " + methodName + "()");
        System.out.println();
    }

    // ─── AfterReturning Advice ─────────────────────────────────────────────────

    /**
     * AFTER RETURNING ADVICE — Fires ONLY when the method completes successfully.
     * Records a "Transaction Successful" message and stores audit log.
     *
     * Intelligently extracts account number and amount from method arguments.
     */
    @AfterReturning(pointcut = "allServiceMethods()", returning = "result")
    public void logTransactionSuccess(JoinPoint joinPoint, Object result) {

        String   methodName = joinPoint.getSignature().getName();
        Object[] args       = joinPoint.getArgs();

        System.out.println("  ✔  [AfterReturning] Transaction Successful!");

        switch (methodName) {

            case "deposit" -> {
                Long   accNo  = (Long)   args[0];
                Double amount = (Double) args[1];
                System.out.println("  ✔  Deposited ₹" + amount + " into account " + accNo);
                auditService.addLog("Deposit", accNo, amount);
            }

            case "withdraw" -> {
                Long   accNo  = (Long)   args[0];
                Double amount = (Double) args[1];
                System.out.println("  ✔  Withdrawn ₹" + amount + " from account " + accNo);
                auditService.addLog("Withdraw", accNo, amount);
            }

            case "transfer" -> {
                Long   fromAcc = (Long)   args[0];
                Long   toAcc   = (Long)   args[1];
                Double amount  = (Double) args[2];
                System.out.println("  ✔  Transferred ₹" + amount
                                   + " from account " + fromAcc
                                   + " to account " + toAcc);
                auditService.addLog("Transfer", fromAcc, amount);
            }

            case "getBalance" -> {
                Long   accNo   = (Long) args[0];
                Double balance = (Double) result;
                System.out.println("  ✔  Balance Inquiry for account " + accNo
                                   + " returned: ₹" + balance);
                auditService.addLog("Balance Inquiry", accNo, null);
            }

            default -> System.out.println("  ✔  Operation completed: " + methodName);
        }
    }

    // ─── AfterThrowing Advice ──────────────────────────────────────────────────

    /**
     * AFTER THROWING ADVICE — Fires when any AccountService method throws an exception.
     * Prints the failure reason without modifying the service code.
     */
    @AfterThrowing(pointcut = "allServiceMethods()", throwing = "ex")
    public void logTransactionFailure(JoinPoint joinPoint, Throwable ex) {
        String methodName = joinPoint.getSignature().getName();
        System.out.println("  ✘  [AfterThrowing] Transaction Failed!");
        System.out.println("  ✘  Method  : " + methodName + "()");
        System.out.println("  ✘  Reason  : " + ex.getMessage());
        System.out.println("  ✘  Type    : " + ex.getClass().getSimpleName());
    }

    // ─── Around Advice ─────────────────────────────────────────────────────────

    /**
     * AROUND ADVICE — Challenge Requirement 1: @TrackTransaction only.
     * Fires around methods annotated with @TrackTransaction.
     * Measures and logs execution time in milliseconds.
     *
     * Applied to: deposit(), withdraw(), transfer()
     * NOT applied to: getBalance() (no @TrackTransaction annotation)
     */
    @Around("trackTransactionMethods()")
    public Object measureExecutionTime(ProceedingJoinPoint proceedingJoinPoint)
        throws Throwable {

        String methodName = proceedingJoinPoint.getSignature().getName();

        long startTime = System.currentTimeMillis();

        Object result;
        try {
            // Proceed with the actual method execution
            result = proceedingJoinPoint.proceed();
        } catch (Throwable ex) {
            // Re-throw so @AfterThrowing advice can also fire
            throw ex;
        } finally {
            long endTime       = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            System.out.println("  ⏱  [Around Advice] " + methodName + "() executed in "
                               + executionTime + " ms");
        }

        return result;
    }
}
