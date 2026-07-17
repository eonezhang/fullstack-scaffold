package com.example.webapp.oms.infrastructure.persistence.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webapp.oms.infrastructure.persistence.entity.OrderPO;

public interface OrderJpaRepository extends JpaRepository<OrderPO, Long> {}
