package az.kapitalbank.inventoryservice.controller;


import az.kapitalbank.inventoryservice.dto.InventoryRequest;
import az.kapitalbank.inventoryservice.dto.InventoryResponse;
import az.kapitalbank.inventoryservice.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/inventory")
public class InventoryController {
    private final InventoryService inventoryService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<InventoryResponse> isInStock(@RequestParam List<String> skuCode) {
        return inventoryService.isInStock(skuCode);
    }

    @PostMapping
    public ResponseEntity<InventoryResponse> addStock(@RequestBody InventoryRequest inventoryRequest) {
        return ResponseEntity.ok(inventoryService.save(inventoryRequest));
    }
}