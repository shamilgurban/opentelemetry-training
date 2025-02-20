package az.kapitalbank.productservice.mapper;



import az.kapitalbank.productservice.dto.ProductRequest;
import az.kapitalbank.productservice.dto.ProductResponse;
import az.kapitalbank.productservice.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    Product map(ProductRequest request);

    ProductResponse mapToResponse(Product product);

    Product update(@MappingTarget Product product, ProductRequest request);
}
