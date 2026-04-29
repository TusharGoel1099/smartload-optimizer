package com.smartload.mapper;

import com.smartload.domain.Order;
import com.smartload.domain.Truck;
import com.smartload.dto.request.OrderRequest;
import com.smartload.dto.request.TruckRequest;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DomainMapper {

    public Truck toTruck(TruckRequest request) {
        return new Truck(
                request.getId(),
                request.getMaxWeightLbs(),
                request.getMaxVolumeCuft()
        );
    }


    public Order toOrder(OrderRequest request) {
        return new Order(
                request.getId(),
                request.getPayoutCents(),
                request.getWeightLbs(),
                request.getVolumeCuft(),
                request.getOrigin(),
                request.getDestination(),
                request.getPickupDate(),
                request.getDeliveryDate(),
                request.isHazmat()
        );
    }

    public List<Order> toOrders(List<OrderRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return Collections.emptyList();
        }
        return requests.stream()
                .map(this::toOrder)
                .collect(Collectors.toList());
    }
}
