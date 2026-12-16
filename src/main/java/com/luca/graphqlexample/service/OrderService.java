package com.luca.graphqlexample.service;

import com.luca.graphqlexample.exception.NotFoudException;
import com.luca.graphqlexample.model.Order;
import com.luca.graphqlexample.model.OrderStatus;
import com.luca.graphqlexample.model.User;
import com.luca.graphqlexample.repository.OrderDao;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class OrderService {
    private final OrderDao orderDao;

    public OrderService(OrderDao orderDao) {
        this.orderDao = orderDao;
    }

    public List<Order> findAll(OrderStatus status) {
        return status == null
                ? orderDao.findAll(Sort.by("id"))
                : orderDao.findByStatus(status);
    }

    public Order findById(Long id) {
        return orderDao.findById(id)
                .orElseThrow(() -> new NotFoudException("Ordine " + id + " non trovato"));
    }

    public List<Order> findByUserId(Long userId) {
        return orderDao.findUserById(userId);

    }

    public Map<Long, List<Order>> findByUserIds(Collection<Long> userIds) {
        return orderDao.findByUserIdIn(userIds)
                .stream().collect(Collectors.groupingBy(o -> o.getUser().getId()));
    }


}
