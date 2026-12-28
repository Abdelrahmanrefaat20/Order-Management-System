package Order;

import Payment.PaymentMethod;
import Product.Product;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private static int nextOrderNumber = 1001;
    private  String orderId;
    private  String customerName;
    private  List<OrderItem> items;
    private OrderStatus status;

    private PaymentMethod paymentMethod;
    private double paymentFee;
    private double amountPaid;

    public Order(String orderId, String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name must not be null or blank.");
        }
        this.customerName = customerName;
        this.orderId = "ORD-" + nextOrderNumber;
        nextOrderNumber++;


        this.items = new ArrayList<>();
        this.status = OrderStatus.PENDING;
        this.paymentMethod = null;
        this.paymentFee = 0.0;
        this.amountPaid = 0.0;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public double getPaymentFee() {
        return paymentFee;
    }

    public double getAmountPaid() {
        return amountPaid;
    }

    public List<OrderItem> getItems() {
        return items;
    }



    public  OrderItem addItem(Product product, int quantity){
        if (status !=OrderStatus.PENDING){
            throw new IllegalStateException("Items can only be added while the order is PENDING.");
        }
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null.");
        }
        if (quantity < 1 || quantity > 50) {
            throw new IllegalArgumentException("Quantity must be between 1 and 50.");
        }

        for (int i = 0; i < items.size(); i++) {
            OrderItem item = items.get(i);
            if (item.getProduct().getId().equals(product.getId())) {
                item.increaseQuantity(quantity);
                return item;
            }
        }
        OrderItem newItem = new OrderItem(product, quantity);
        items.add(newItem);
        return newItem;

    }

    public void removeItem(String productId){
        if (status !=OrderStatus.PENDING){
            throw new IllegalStateException("Items can only be removed while the order is PENDING.");
        }
        if (productId == null || productId.trim().isEmpty()) {
            throw new IllegalArgumentException("Product id must not be null or blank.");
        }

        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProduct().getId().equals(productId)){
                items.remove(i);
                return;
            }

        }
        throw new IllegalArgumentException("No item with product id " + productId + " in this order.");

    }


    public double calculateTotal(){
        double total = 0.0;
        for (int i = 0; i < items.size(); i++) {
            total+=items.get(i).getTotal();
        }
        return total;
    }


    public boolean pay(PaymentMethod method){
        if (method == null) {
            throw new IllegalArgumentException("Payment method must not be null.");
        }
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Cannot pay order " + orderId + " because it is " + status + ".");
        }

        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot pay for an empty order.");
        }

        double total = calculateTotal();
        double fee = method.calculateFee(total);
        double amount = total + fee;


       if ( !method.pay(amount )){
           return false;
       }

        this.paymentMethod = method;
        this.paymentFee = fee;
        this.amountPaid = amount;
        this.status = OrderStatus.PAID;
        return true;
    }

    public void ship(){
         if ( !status.canMoveTo(OrderStatus.SHIPPED)) {
             throw new IllegalStateException(
                     "Cannot move order " + orderId + " from " + status + " to SHIPPED.");
         }
        this.status = OrderStatus.SHIPPED;
    }

    public void deliver(){
        if ( !status.canMoveTo(OrderStatus.DELIVERED)) {
            throw new IllegalStateException(
                    "Cannot move order " + orderId + " from " + status + " to DELIVERED"  + ".");
        }
        this.status = OrderStatus.DELIVERED;
    }
    public double cancel(){
        double refund = 0.0;
        if ( !status.canMoveTo(OrderStatus.CANCELLED)) {
            throw new IllegalStateException("Cannot move order " + orderId + " from " + status + " to CANCELLED.");
        }

        if (status == OrderStatus.PENDING) {
            refund = 0.0;
        } else if (status == OrderStatus.PAID) {
            refund = calculateTotal();
        }
        this.status = OrderStatus.CANCELLED;
        return refund;
        
    }
}
