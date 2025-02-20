package az.kapitalbank.orderservice.mapper;



import az.kapitalbank.orderservice.dto.OrderItemDto;
import az.kapitalbank.orderservice.dto.OrderRequest;
import az.kapitalbank.orderservice.dto.OrderResponse;
import az.kapitalbank.orderservice.entity.Order;
import az.kapitalbank.orderservice.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    Order map(OrderRequest request);

    OrderResponse mapToDto(Order entity);

    @Mapping(source = "dto.id", target = "id")
    OrderItem orderItemDtoToEntity(OrderItemDto dto);

    @Mapping(source = "entity.id", target = "id")
    OrderItemDto orderItemToDto(OrderItem entity);

}
