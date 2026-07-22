package cn.tripcrm.authserver.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;

/** Enables Redis-backed HTTP sessions for browser login and single sign-on. */
@Configuration(proxyBeanMethods = false)
@EnableRedisHttpSession
public class AuthServerSessionConfiguration {}
