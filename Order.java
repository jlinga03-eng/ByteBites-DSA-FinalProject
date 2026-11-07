
package data;

public class Order {

    private int orderNumber;
    private String items;
    private double total;
    private String status;

    public Order(int orderNumber, String items, double total) {
        this.orderNumber = orderNumber;
        this.items = items;
        this.total = total;
        this.status = "Pending";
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
