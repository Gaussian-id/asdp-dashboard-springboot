package com.asdp.dashboard.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Maps the existing T_SERVICE_ORDER table (created by the Next.js Oracle
 * migration, see oracle/schema.sql) - this service writes to the same table
 * the 7 read endpoints already query via stored procedures.
 *
 * IDs and defaults (status, priority, timestamps) are set explicitly in Java
 * rather than relying on the table's Oracle-side DEFAULT expressions, so the
 * write path is self-contained and doesn't depend on DB-generated values
 * being read back after insert.
 */
@Entity
@Table(name = "T_SERVICE_ORDER")
public class ServiceOrder {

    @Id
    @Column(name = "SERVICE_ORDER_ID", length = 36)
    private String serviceOrderId;

    @Column(name = "SERVICE_ORDER_NO", nullable = false, unique = true, length = 50)
    private String serviceOrderNo;

    @Column(name = "PORT_ID", nullable = false, length = 36)
    private String portId;

    @Column(name = "SHIP_ID", length = 36)
    private String shipId;

    @Column(name = "ORDER_STATUS", length = 30)
    private String orderStatus;

    @Column(name = "PRIORITY", length = 10)
    private String priority;

    @Column(name = "OUTSTANDING_BALANCE", precision = 18, scale = 2)
    private BigDecimal outstandingBalance;

    @Column(name = "CREATED_DATE")
    private OffsetDateTime createdDate;

    @Column(name = "CREATED_BY", length = 50)
    private String createdBy;

    @OneToMany(mappedBy = "serviceOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ServiceOrderItem> items = new ArrayList<>();

    @PrePersist
    void prePersist() {
        if (serviceOrderId == null) {
            serviceOrderId = UUID.randomUUID().toString();
        }
        if (serviceOrderNo == null) {
            serviceOrderNo = "SO-" + System.currentTimeMillis();
        }
        if (orderStatus == null) {
            orderStatus = "PENDING";
        }
        if (priority == null) {
            priority = "NORMAL";
        }
        if (outstandingBalance == null) {
            outstandingBalance = BigDecimal.ZERO;
        }
        if (createdDate == null) {
            createdDate = OffsetDateTime.now();
        }
    }

    public void addItem(ServiceOrderItem item) {
        items.add(item);
        item.setServiceOrder(this);
    }

    public String getServiceOrderId() {
        return serviceOrderId;
    }

    public String getServiceOrderNo() {
        return serviceOrderNo;
    }

    public void setServiceOrderNo(String serviceOrderNo) {
        this.serviceOrderNo = serviceOrderNo;
    }

    public String getPortId() {
        return portId;
    }

    public void setPortId(String portId) {
        this.portId = portId;
    }

    public String getShipId() {
        return shipId;
    }

    public void setShipId(String shipId) {
        this.shipId = shipId;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public BigDecimal getOutstandingBalance() {
        return outstandingBalance;
    }

    public void setOutstandingBalance(BigDecimal outstandingBalance) {
        this.outstandingBalance = outstandingBalance;
    }

    public OffsetDateTime getCreatedDate() {
        return createdDate;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public List<ServiceOrderItem> getItems() {
        return items;
    }
}
