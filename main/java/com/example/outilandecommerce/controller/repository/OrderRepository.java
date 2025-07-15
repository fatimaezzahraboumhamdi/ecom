package com.example.outilandecommerce.repository;

import com.example.outilandecommerce.entity.Order;
import com.example.outilandecommerce.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);
    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);
}