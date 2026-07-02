package com.asdp.dashboard.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/** Maps the existing T_SERVICE_ORDER_ITEM table - one row per requested service type. */
@Entity
@Table(name = "T_SERVICE_ORDER_ITEM")
public class ServiceOrderItem {

    @Id
    @Column(name = "ORDER_ITEM_ID", length = 36)
    private String orderItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SERVICE_ORDER_ID", nullable = false)
    private ServiceOrder serviceOrder;

    @Column(name = "SERVICE_TYPE_ID", nullable = false, length = 36)
    private String serviceTypeId;

    @Column(name = "QUANTITY_ORDERED", precision = 12, scale = 3)
    private BigDecimal quantityOrdered;

    @Column(name = "UNIT_OF_MEASURE", length = 30)
    private String unitOfMeasure;

    @Column(name = "ITEM_STATUS", length = 20)
    private String itemStatus;

    @Column(name = "CREATED_DATE")
    private OffsetDateTime createdDate;

    @PrePersist
    void prePersist() {
        if (orderItemId == null) {
            orderItemId = UUID.randomUUID().toString();
        }
        if (itemStatus == null) {
            itemStatus = "PENDING";
        }
        if (createdDate == null) {
            createdDate = OffsetDateTime.now();
        }
    }

    public String getOrderItemId() {
        return orderItemId;
    }

    public ServiceOrder getServiceOrder() {
        return serviceOrder;
    }

    public void setServiceOrder(ServiceOrder serviceOrder) {
        this.serviceOrder = serviceOrder;
    }

    public String getServiceTypeId() {
        return serviceTypeId;
    }

    public void setServiceTypeId(String serviceTypeId) {
        this.serviceTypeId = serviceTypeId;
    }

    public BigDecimal getQuantityOrdered() {
        return quantityOrdered;
    }

    public void setQuantityOrdered(BigDecimal quantityOrdered) {
        this.quantityOrdered = quantityOrdered;
    }

    public String getUnitOfMeasure() {
        return unitOfMeasure;
    }

    public void setUnitOfMeasure(String unitOfMeasure) {
        this.unitOfMeasure = unitOfMeasure;
    }

    public String getItemStatus() {
        return itemStatus;
    }
}
