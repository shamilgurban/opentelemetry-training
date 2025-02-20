package az.kapitalbank.orderservice.repository;


import az.kapitalbank.orderservice.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
