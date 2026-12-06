
package ma.enset.analyticsservice.analytics;

import java.math.BigDecimal;

public class OrderAnalytics {

    private long orderCount;
    private BigDecimal totalAmount;

    private String windowStart;
    private String windowEnd;

    public OrderAnalytics() {
        this.orderCount = 0;
        this.totalAmount = BigDecimal.ZERO;
    }

    public void addOrder(BigDecimal amount) {
        this.orderCount++;
        this.totalAmount = this.totalAmount.add(amount);
    }

    public long getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(long orderCount) {
        this.orderCount = orderCount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getWindowStart() {
        return windowStart;
    }

    public void setWindowStart(String windowStart) {
        this.windowStart = windowStart;
    }

    public String getWindowEnd() {
        return windowEnd;
    }

    public void setWindowEnd(String windowEnd) {
        this.windowEnd = windowEnd;
    }
}
