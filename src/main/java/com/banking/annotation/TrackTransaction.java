package com.banking.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Challenge Requirement 1 — Custom Annotation: @TrackTransaction
 *
 * Applied on: deposit(), withdraw(), transfer()
 *
 * The Around advice in BankingAspect uses this annotation as its
 * pointcut to measure and log execution time ONLY for methods
 * annotated with @TrackTransaction.
 *
 * Usage:
 *   @TrackTransaction
 *   public void deposit(Long accNo, Double amount) { ... }
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface TrackTransaction {
}
