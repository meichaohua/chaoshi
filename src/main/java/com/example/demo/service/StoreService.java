package com.example.demo.service;

import com.example.demo.dto.StoreDto;
import com.example.demo.entity.Store;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * 门店信息服务接口
 */
public interface StoreService {
    /**
     * 获取所有门店
     */
    List<Store> getAllStores();

    /**
     * 分页获取门店
     */
    Page<Store> getStores(Pageable pageable);

    /**
     * 根据ID获取门店
     */
    Store getStoreById(Long id);

    /**
     * 获取默认门店
     */
    Store getDefaultStore();

    /**
     * 保存门店信息
     */
    Store saveStore(Store store);

    /**
     * 更新门店信息
     */
    Store updateStore(Long id, StoreDto storeDto);

    /**
     * 删除门店
     */
    void deleteStore(Long id);

    /**
     * 根据名称搜索门店
     */
    List<Store> searchStoresByName(String name);
}