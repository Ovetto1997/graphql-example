package com.luca.graphqlexample.repository;

import com.luca.graphqlexample.model.Order;
import com.luca.graphqlexample.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface OrderDao extends JpaRepository<Order, Long> {
    List<Order> findByStatus(OrderStatus status);
    List<Order> findUserById(Long userId);
    List<Order> findByUserIdIn(Collection<Long> userIds);

}
