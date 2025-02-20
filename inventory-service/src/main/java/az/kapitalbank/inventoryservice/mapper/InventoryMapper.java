package az.kapitalbank.inventoryservice.mapper;



import az.kapitalbank.inventoryservice.dto.InventoryRequest;
import az.kapitalbank.inventoryservice.dto.InventoryResponse;
import az.kapitalbank.inventoryservice.entity.Inventory;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InventoryMapper {

    Inventory map(InventoryRequest request);

    InventoryResponse mapToResponse(Inventory product);
}
