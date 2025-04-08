package az.kapitalbank.inventoryservice.service;


import az.kapitalbank.inventoryservice.dto.InventoryRequest;
import az.kapitalbank.inventoryservice.dto.InventoryResponse;
import az.kapitalbank.inventoryservice.entity.Inventory;
import az.kapitalbank.inventoryservice.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {
    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }


    public List<InventoryResponse> isInStock(List<String> skuCode) {
        return inventoryRepository.findBySkuCodeIn(skuCode).stream()
                .map(inventory -> InventoryResponse.builder()
                        .skuCode(inventory.getSkuCode())
                        .isInStock(inventory.getQuantity() > 0)
                        .build()
                ).toList();
    }

    @Transactional
    public InventoryResponse save(InventoryRequest inventoryRequest) {
       var inventoryOptional = inventoryRepository.findBySkuCode(inventoryRequest.getSkuCode());
       Inventory inventory;
       if (inventoryOptional.isEmpty()) {
           inventory = new Inventory(inventoryRequest.getSkuCode(), inventoryRequest.getQuantity());
       } else {
           inventory = inventoryOptional.get();
           var updatedQuantity = inventory.getQuantity() + inventoryRequest.getQuantity();
           inventory.setQuantity(updatedQuantity);
       }
       
       inventoryRepository.save(inventory);

        return InventoryResponse.builder()
                .skuCode(inventory.getSkuCode())
                .isInStock(inventory.getQuantity() > 0)
                .build();
    }

}