package az.kapitalbank.inventoryservice.service;


import az.kapitalbank.inventoryservice.dto.InventoryRequest;
import az.kapitalbank.inventoryservice.dto.InventoryResponse;
import az.kapitalbank.inventoryservice.entity.Inventory;
import az.kapitalbank.inventoryservice.mapper.InventoryMapper;
import az.kapitalbank.inventoryservice.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;
    private final InventoryMapper inventoryMapper;

    @Transactional(readOnly = true)
    public List<InventoryResponse> isInStock(List<String> skuCode) {
        return inventoryRepository.findBySkuCodeIn(skuCode).stream()
                .map(inventory -> InventoryResponse.builder()
                        .skuCode(inventory.getSkuCode())
                        .isInStock(inventory.getQuantity() > 0)
                        .build()
                ).toList();
    }

    public InventoryResponse save(InventoryRequest inventoryRequest) {
       var inventoryOptional = inventoryRepository.findBySkuCode(inventoryRequest.getSkuCode());

       if (inventoryOptional.isEmpty()) {
           var inventory = new Inventory(inventoryRequest.getSkuCode(), inventoryRequest.getQuantity());
           return inventoryMapper.mapToResponse(inventoryRepository.save(inventory));
       } else {
           var inventory = inventoryOptional.get();
           var updatedQuantity = inventory.getQuantity() + inventoryRequest.getQuantity();
           inventory.setQuantity(updatedQuantity);
           return inventoryMapper.mapToResponse(inventoryRepository.save(inventory));
       }
    }

}