package com.smartload.optimizer;

import com.smartload.domain.Order;
import com.smartload.domain.Truck;

import java.util.List;

public interface OptimizationStrategy {

    OptimizationResult optimize(Truck truck, List<Order> orders);
}
