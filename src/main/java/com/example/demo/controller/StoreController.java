package com.example.demo.controller;

import com.example.demo.dto.StoreDto;
import com.example.demo.entity.Store;
import com.example.demo.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 门店信息Controller
 */
@RestController
@RequestMapping("/api/settings/stores")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    /**
     * 获取所有门店
     */
    @GetMapping
    public ResponseEntity<List<Store>> getAllStores() {
        return ResponseEntity.ok(storeService.getAllStores());
    }

    /**
     * 分页获取门店
     */
    @GetMapping("/page")
    public ResponseEntity<Page<Store>> getStores(Pageable pageable) {
        return ResponseEntity.ok(storeService.getStores(pageable));
    }

    /**
     * 根据ID获取门店
     */
    @GetMapping("/{id}")
    public ResponseEntity<Store> getStoreById(@PathVariable Long id) {
        return ResponseEntity.ok(storeService.getStoreById(id));
    }

    /**
     * 获取默认门店
     */
    @GetMapping("/default")
    public ResponseEntity<Store> getDefaultStore() {
        return ResponseEntity.ok(storeService.getDefaultStore());
    }

    /**
     * 创建门店
     */
    @PostMapping
    public ResponseEntity<Store> createStore(@RequestBody Store store) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(storeService.saveStore(store));
    }

    /**
     * 更新门店
     */
    @PutMapping("/{id}")
    public ResponseEntity<Store> updateStore(@PathVariable Long id, @RequestBody StoreDto storeDto) {
        return ResponseEntity.ok(storeService.updateStore(id, storeDto));
    }

    /**
     * 删除门店
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStore(@PathVariable Long id) {
        storeService.deleteStore(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 搜索门店
     */
    @GetMapping("/search")
    public ResponseEntity<List<Store>> searchStores(@RequestParam String name) {
        return ResponseEntity.ok(storeService.searchStoresByName(name));
    }
}