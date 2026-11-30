package org.system.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.system.model.Cart;
import org.system.model.Merchandise;
import org.system.model.User;

import java.util.List;
import java.util.Optional;

public interface CartDao extends JpaRepository<Cart, String>{
    Optional<Cart> findCartByUser(User user);
    Optional<Cart> findByUser(User user);

    List<Cart> findAllByCartItemList_Merchandise(Merchandise merchandise);
}

