package com.asdp.dashboard.service;

import com.asdp.dashboard.dto.request.CreateServiceRequestRequest;
import com.asdp.dashboard.dto.request.ServiceOrderItemRequest;
import com.asdp.dashboard.dto.response.CreateServiceRequestResponse;
import com.asdp.dashboard.entity.ServiceOrder;
import com.asdp.dashboard.entity.ServiceOrderItem;
import com.asdp.dashboard.repository.ServiceOrderJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

/**
 * Writes to the same T_SERVICE_ORDER / T_SERVICE_ORDER_ITEM tables the 7 read
 * endpoints already query, but through JPA/Hibernate instead of a stored
 * procedure - a deliberate contrast with the proc-based read path so both
 * data-access styles are demonstrated in one service.
 */
@Service
public class ServiceRequestWriteService {

    private final ServiceOrderJpaRepository repository;

    public ServiceRequestWriteService(ServiceOrderJpaRepository repository) {
        this.repository = repository;
    }

    /**
     * Inserts the order header and all item lines in a single transaction -
     * either the whole service request is created, or none of it is.
     */
    @Transactional
    public CreateServiceRequestResponse createServiceRequest(CreateServiceRequestRequest request) {
        ServiceOrder order = new ServiceOrder();
        order.setPortId(request.portId());
        order.setShipId(request.shipId());

        for (ServiceOrderItemRequest itemRequest : request.items()) {
            ServiceOrderItem item = new ServiceOrderItem();
            item.setServiceTypeId(itemRequest.serviceTypeId());
            item.setQuantityOrdered(itemRequest.quantityOrdered());
            item.setUnitOfMeasure(itemRequest.unitOfMeasure());
            order.addItem(item);
        }

        ServiceOrder saved = repository.save(order);

        return new CreateServiceRequestResponse(
                saved.getServiceOrderId(),
                saved.getServiceOrderNo(),
                saved.getOrderStatus(),
                saved.getCreatedDate().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
    }
}
