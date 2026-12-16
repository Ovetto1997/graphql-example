package com.luca.graphqlexample.controller;

import com.luca.graphqlexample.model.Order;
import com.luca.graphqlexample.model.OrderStatus;
import com.luca.graphqlexample.model.User;
import com.luca.graphqlexample.service.OrderService;
import com.luca.graphqlexample.service.UserService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
public class OrderController {
    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @QueryMapping
    public List<Order> orders(@Argument OrderStatus status) {
        return orderService.findAll(status);
    }

    @QueryMapping
    public Order order(@Argument Long id) {
        return orderService.findById(id);
    }

    @BatchMapping(typeName = "Order", field = "user")
    public Map<Order, User> user(List<Order> orders) {
        Set<Long> userIds = orders.stream()
                .map(o -> o.getUser().getId())
                .collect(Collectors.toSet());
        Map<Long, User> usersById = userService.findAllByIds(userIds);

        return orders.stream().collect(Collectors.toMap(
                Function.identity(),
                o -> usersById.get(o.getUser().getId()),
                (a, b) -> a));
    }
}
