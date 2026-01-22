package com.example.demo.repository;

import com.example.demo.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    @Query(value = "SELECT c.name as category, SUM(i.quantity) as totalQuantity " +
            "FROM inventory i " +
            "JOIN products p ON i.product_id = p.id " +
            "LEFT JOIN categories c ON p.category_id = c.id " +
            "WHERE (:category IS NULL OR c.name = :category) " +
            "GROUP BY c.name " +
            "ORDER BY totalQuantity DESC",
            nativeQuery = true)
    List<Object[]> getInventoryDistribution(@Param("category") String category);

    @Query(value = "SELECT p.id, p.name, i.quantity as currentStock, i.safe_stock as safeStock " +
            "FROM inventory i " +
            "JOIN products p ON i.product_id = p.id " +
            "WHERE (i.quantity / i.safe_stock) * 100 < :threshold " +
            "ORDER BY (i.quantity / i.safe_stock) * 100 ASC",
            nativeQuery = true)
    List<Object[]> getInventoryAlerts(@Param("threshold") Integer threshold);
}