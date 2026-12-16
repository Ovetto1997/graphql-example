package com.luca.graphqlexample.service;

import com.luca.graphqlexample.dto.UserInput;
import com.luca.graphqlexample.exception.BusinessException;
import com.luca.graphqlexample.exception.NotFoudException;
import com.luca.graphqlexample.model.User;
import com.luca.graphqlexample.repository.UserDao;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public List<User> findAll(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, 100);
        return userDao.findAll(PageRequest.of(safePage, safeSize, Sort.by("id")))
                .getContent();
    }

    public User findById(Long id) {
        return userDao.findById(id)
                .orElseThrow(() -> new NotFoudException("Utente " + id + " non trovato"));
    }

    @Transactional
    public User create(UserInput input) {
        String email = input.email().trim().toLowerCase();
        if (userDao.existsByEmail(email)) {
            throw new BusinessException("Email già registrata " + email);
        }
        User user = new User();
        user.setName(input.name().trim());
        user.setEmail(email);
        return userDao.save(user);
    }

    public Map<Long, User> findAllByIds(Collection<Long> ids) {
        return userDao.findAllById(ids)
                .stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
    }
}
