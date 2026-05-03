package org.watchdogs.juno.domain.aspect.wallet;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class WalletLoggingAspect {
	private static final Logger log = LoggerFactory.getLogger(WalletLoggingAspect.class);

	@Around("execution(* org.watchdogs.juno.domain.service.wallet.CreateWalletService.createWallet(..))")
	public Object logCreateWallet(ProceedingJoinPoint joinPoint) throws Throwable {
		log.info("Creating wallet | args={}", joinPoint.getArgs());
		try {
			Object result = joinPoint.proceed();
			log.debug("Wallet created successfully | result={}", result);
			return result;
		} catch (Exception e) {
			log.error("Failed to create wallet | reason={}", e.getMessage(), e);
			throw e;
		}
	}
}
