package cn.tripcrm.apigateway.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.session.data.redis.config.annotation.web.server.EnableRedisWebSession;

/** Enables Redis-backed reactive WebSession storage for OIDC sessions. */
@Configuration(proxyBeanMethods = false)
@EnableRedisWebSession
public class GatewaySessionConfiguration {}
