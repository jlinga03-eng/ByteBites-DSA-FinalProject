
package data;

public class Order {

    private int orderId;
    private int orderNumber;
    private String items;
    private double total;
    private String status;

    // Existing constructor – retained for compatibility
    public Order(int orderNumber, String items, double total) {
        this(0, orderNumber, items, total);
    }

    // New constructor with database ID
    public Order(int orderId, int orderNumber, String items, double total) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.items = items;
        this.total = total;
        this.status = "Pending";
    }

    public int getOrderId() {
        return orderId;
    }

    public int getOrderNumber() {
        return orderNumber;
    }

    public String getItems() {
        return items;
    }

    public double getTotal() {
        return total;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
