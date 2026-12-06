
package ma.enset.analyticsservice.analytics;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import ma.enset.analyticsservice.events.OrderCreatedEvent;

import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.KGroupedStream;
import org.apache.kafka.streams.kstream.KTable;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.TimeWindows;
import org.apache.kafka.streams.kstream.Windowed;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.support.serializer.JsonSerde;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OrderAnalyticsProcessor {

    private final ObjectMapper objectMapper;
    private final Properties kafkaStreamsProperties;

    private KafkaStreams kafkaStreams;

    private final Map<String, OrderAnalytics> analyticsResults =
            new ConcurrentHashMap<>();

    public OrderAnalyticsProcessor(
            ObjectMapper objectMapper,
            @Qualifier("kafkaStreamsProperties")
            Properties kafkaStreamsProperties) {

        this.objectMapper = objectMapper;
        this.kafkaStreamsProperties = kafkaStreamsProperties;
    }

    @PostConstruct
    public void start() {

        StreamsBuilder builder = new StreamsBuilder();

        // 1. Read events from Kafka topic
        KStream<String, String> source =
                builder.stream(
                        "orders",
                        Consumed.with(Serdes.String(), Serdes.String())
                );

        // 2. Convert JSON into OrderCreatedEvent
        KStream<String, OrderCreatedEvent> orders =
                source.mapValues(this::convertEvent)
                        .filter((key, event) ->
                                event != null
                                        && event.getOrderId() != null
                                        && event.getTotalAmount() != null
                        );

        // 3. Use the same key to aggregate all orders together
        KStream<String, OrderCreatedEvent> keyedOrders =
                orders.selectKey((key, event) -> "all-orders");

        // 4. Group orders
        KGroupedStream<String, OrderCreatedEvent> groupedOrders =
                keyedOrders.groupByKey(
                        Grouped.with(
                                Serdes.String(),
                                new JsonSerde<>(OrderCreatedEvent.class)
                        )
                );

        // 5. Create tumbling windows of 5 seconds
        KTable<Windowed<String>, OrderAnalytics> aggregatedOrders =
                groupedOrders
                        .windowedBy(
                                TimeWindows.ofSizeAndGrace(
                                        Duration.ofSeconds(5),
                                        Duration.ZERO
                                )
                        )
                        .aggregate(
                                OrderAnalytics::new,

                                (key, event, analytics) -> {
                                    analytics.addOrder(
                                            event.getTotalAmount()
                                    );
                                    return analytics;
                                },

                                Materialized.with(
                                        Serdes.String(),
                                        new JsonSerde<>(OrderAnalytics.class)
                                )
                        );

        // 6. Update the results after each aggregation
        aggregatedOrders.toStream()
                .foreach((windowedKey, analytics) -> {

                    String windowStart =
                            windowedKey.window()
                                    .startTime()
                                    .toString();

                    String windowEnd =
                            windowedKey.window()
                                    .endTime()
                                    .toString();

                    analytics.setWindowStart(windowStart);
                    analytics.setWindowEnd(windowEnd);

                    analyticsResults.put(windowStart, analytics);

                    System.out.println("===== ORDER ANALYTICS =====");
                    System.out.println("Window start: " + windowStart);
                    System.out.println("Window end: " + windowEnd);
                    System.out.println(
                            "Order count: " + analytics.getOrderCount()
                    );
                    System.out.println(
                            "Total amount: " + analytics.getTotalAmount()
                    );
                });

        // 7. Start Kafka Streams
        kafkaStreams = new KafkaStreams(
                builder.build(),
                kafkaStreamsProperties
        );

        kafkaStreams.start();

        System.out.println("Kafka Streams started successfully!");
    }

    private OrderCreatedEvent convertEvent(String json) {

        try {
            return objectMapper.readValue(
                    json,
                    OrderCreatedEvent.class
            );

        } catch (Exception e) {

            System.err.println(
                    "Invalid order event: " + json
            );

            return null;
        }
    }

    public Map<String, OrderAnalytics> getAnalyticsResults() {
        return analyticsResults;
    }

    @PreDestroy
    public void stop() {

        if (kafkaStreams != null) {
            kafkaStreams.close(Duration.ofSeconds(10));
        }
    }
}
