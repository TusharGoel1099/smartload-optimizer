package com.smartload.compatibility;

import com.smartload.domain.Order;

import java.util.List;


public interface CompatibilityFilter {

    List<List<Order>> groupCompatibleOrders(List<Order> orders);
}
