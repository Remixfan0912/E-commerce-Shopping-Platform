package org.system.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.system.model.Order;
import org.system.model.User;

import java.util.List;

public interface OrderDao extends JpaRepository<Order, String> {
    List<Order> findAllByUser(User user);
}
