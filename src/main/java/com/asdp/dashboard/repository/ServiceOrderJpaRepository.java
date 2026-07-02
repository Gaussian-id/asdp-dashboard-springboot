package com.asdp.dashboard.repository;

import com.asdp.dashboard.entity.ServiceOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceOrderJpaRepository extends JpaRepository<ServiceOrder, String> {
}
