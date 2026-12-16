package com.luca.graphqlexample.controller;

import com.luca.graphqlexample.dto.UserInput;
import com.luca.graphqlexample.model.Order;
import com.luca.graphqlexample.model.User;
import com.luca.graphqlexample.service.OrderService;
import com.luca.graphqlexample.service.UserService;
import jakarta.validation.Valid;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.BatchMapping;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
public class UserController {

    private final UserService userService;
    private final OrderService orderService;

    public UserController(UserService userService, OrderService orderService) {
        this.userService = userService;
        this.orderService = orderService;
    }

    @QueryMapping
    public List<User> users(@Argument int page, @Argument int size) {
        return userService.findAll(page, size);
    }

    @QueryMapping
    public User user(@Argument Long id) {
        return userService.findById(id);
    }

    @MutationMapping
    public User createUser(@Argument @Valid UserInput input) {
        return userService.create(input);
    }

    @BatchMapping(typeName = "User", field = "orders")
    public Map<User, List<Order>> orders(List<User> users) {
        Map<Long, List<Order>> ordersByUserId =
                orderService.findByUserIds(users.stream().map(User::getId).toList());

        return users.stream().collect(Collectors.toMap(
                Function.identity(),
                u -> ordersByUserId.getOrDefault(u.getId(), List.of()),
                (a, b) -> a));


    }
}
