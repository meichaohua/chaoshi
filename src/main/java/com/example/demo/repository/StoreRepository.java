package com.example.demo.repository;

import com.example.demo.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 门店信息Repository
 */
@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {
    /**
     * 查询所有活跃的门店
     */
    List<Store> findByIsActiveTrue();

    /**
     * 根据门店名称模糊查询
     */
    List<Store> findByStoreNameContaining(String storeName);

    /**
     * 查询默认门店（第一个）
     */
    @Query("SELECT s FROM Store s WHERE s.isActive = true ORDER BY s.id ASC LIMIT 1")
    Store findDefaultStore();
}