package com.banking.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Challenge Requirement 2 — Custom Annotation: @AdminOperation
 *
 * Applied on: transfer()
 *
 * The Before advice in BankingAspect intercepts methods annotated
 * with @AdminOperation and prints:
 *   "⚠ Sensitive Operation Detected"
 * before the method executes.
 *
 * Usage:
 *   @AdminOperation
 *   public void transfer(Long fromAcc, Long toAcc, Double amount) { ... }
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AdminOperation {
}
