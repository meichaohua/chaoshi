package com.example.demo.service.impl;

import com.example.demo.dto.StoreDto;
import com.example.demo.entity.Store;
import com.example.demo.repository.StoreRepository;
import com.example.demo.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 门店信息服务实现
 */
@Service
@RequiredArgsConstructor
public class StoreServiceImpl implements StoreService {

    private final StoreRepository storeRepository;

    @Override
    public List<Store> getAllStores() {
        return storeRepository.findAll();
    }

    @Override
    public Page<Store> getStores(Pageable pageable) {
        return storeRepository.findAll(pageable);
    }

    @Override
    public Store getStoreById(Long id) {
        return storeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("门店不存在"));
    }

    @Override
    public Store getDefaultStore() {
        return storeRepository.findDefaultStore();
    }

    @Override
    @Transactional
    public Store saveStore(Store store) {
        return storeRepository.save(store);
    }

    @Override
    @Transactional
    public Store updateStore(Long id, StoreDto storeDto) {
        Store store = getStoreById(id);
        
        // 更新门店信息
        store.setStoreName(storeDto.getStoreName());
        store.setStoreAddress(storeDto.getStoreAddress());
        store.setContactPhone(storeDto.getContactPhone());
        store.setBusinessHours(storeDto.getBusinessHours());
        store.setManagerName(storeDto.getManagerName());
        store.setManagerPhone(storeDto.getManagerPhone());
        store.setManagerEmail(storeDto.getManagerEmail());
        store.setStoreLogo(storeDto.getStoreLogo());
        store.setStoreDescription(storeDto.getStoreDescription());
        store.setIsActive(storeDto.getIsActive());
        
        return storeRepository.save(store);
    }

    @Override
    @Transactional
    public void deleteStore(Long id) {
        storeRepository.deleteById(id);
    }

    @Override
    public List<Store> searchStoresByName(String name) {
        return storeRepository.findByStoreNameContaining(name);
    }
}