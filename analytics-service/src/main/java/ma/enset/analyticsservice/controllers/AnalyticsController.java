
package ma.enset.analyticsservice.controllers;

import lombok.RequiredArgsConstructor;

import ma.enset.analyticsservice.analytics.OrderAnalytics;
import ma.enset.analyticsservice.analytics.OrderAnalyticsProcessor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final OrderAnalyticsProcessor analyticsProcessor;

    @GetMapping("/orders")
    public Map<String, OrderAnalytics> getOrderAnalytics() {

        return analyticsProcessor.getAnalyticsResults();
    }
}
