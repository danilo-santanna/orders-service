package br.com.challenge.fase5.automotors.adapters.out.persistence.order

import org.springframework.data.jpa.repository.JpaRepository

interface OrderJpaRepository : JpaRepository<OrderEntity, Long>
