package az.kapitalbank.orderservice.metrics;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.metrics.LongCounter;
import org.springframework.stereotype.Component;

@Component
public class OrderServiceMetrics {
    private final LongCounter orderCounter;

    public OrderServiceMetrics(OpenTelemetry openTelemetry) {
        var meter = openTelemetry.getMeter(OrderServiceMetrics.class.getName());

        this.orderCounter = meter.counterBuilder("orders")
                .setDescription("Total number of orders")
                .setUnit("1")
                .build();
    }

    public void recordOrder(String status) {
        orderCounter.add(1,
                Attributes.of(AttributeKey.stringKey("type"), status));
    }
}
