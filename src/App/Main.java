import Product.*;
import Order.*;
import Payment.*;


private static  Scanner scanner = new Scanner(System.in);
private static  Store store = new Store();
void main() {
    boolean running = true;
    while (running) {
        System.out.println();
        System.out.println("===== ShopEase Order Management =====");
        System.out.println("1. View product catalog");
        System.out.println("2. Create new order");
        System.out.println("3. Add item to order");
        System.out.println("4. Remove item from order");
        System.out.println("5. View order details");
        System.out.println("6. Pay for order");
        System.out.println("7. Ship order");
        System.out.println("8. Deliver order");
        System.out.println("9. Cancel order");
        System.out.println("10. List all orders");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
        String choice;
        try {
            choice = scanner.nextLine().trim();
        } catch (NoSuchElementException e) {
            break;
        }
        try {
            switch (choice) {
                case "1": viewCatalog();  break;
                case "2": createOrder();  break;
                case "3": addItem();      break;
                case "4": removeItem();   break;
                case "5": viewOrder();    break;
                case "6": payOrder();     break;
                case "7": shipOrder();    break;
                case "8": deliverOrder(); break;
                case "9": cancelOrder();  break;
                case "10": listOrders();  break;
                case "0": running = false; break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    System.out.println("Goodbye.");


    int choice;
    do {
        System.out.println();
        System.out.println("===== ShopEase Order Management =====");
        System.out.println("1. View product catalog");
        System.out.println("2. Create new order");
        System.out.println("3. Add item to order");
        System.out.println("4. Remove item from order");
        System.out.println("5. View order details");
        System.out.println("6. Pay for order");
        System.out.println("7. Ship order");
        System.out.println("8. Deliver order");
        System.out.println("9. Cancel order");
        System.out.println("10. List all orders");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");

            choice = scanner.nextInt();


        try {
            switch (choice) {
                case 1:  viewCatalog();  break;
                case 2:  createOrder();  break;
                case 3:  addItem();      break;
                case 4:  removeItem();   break;
                case 5:  viewOrder();    break;
                case 6:  payOrder();     break;
                case 7:  shipOrder();    break;
                case 8:  deliverOrder(); break;
                case 9:  cancelOrder();  break;
                case 10: listOrders();   break;
                case 0:  break;
                default: System.out.println("Invalid choice. Please try again.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    } while (choice!=0);

    System.out.println("Goodbye.");
}




private static void viewCatalog() {
    System.out.println("--- Product Catalog ---");
    for (Product p : store.getCatalog()) {
        System.out.printf("%s | %s | %.2f EGP | %s%n", p.getId(), p.getName(), p.getBasePrice(), p.getPricingNote());
    }
}

private static void createOrder() {
    System.out.print("Customer name: ");
    String name = scanner.nextLine();
    Order order = store.createOrder(name);
    System.out.println("Created order " + order.getOrderId()
            + " for " + order.getCustomerName() + " Status: "+ order.getStatus()+ "." );
}

private static void addItem() {
    Order order = findOrder();
    System.out.print("Product ID: ");
    Product product = store.findProduct(scanner.nextLine());
    int quantity =readInt("Quantity (1-50): ");
    order.addItem(product, quantity);
    System.out.println("Added " + quantity + " x " + product.getName()
            + " to " + order.getOrderId() + ".");
}

private static void removeItem() {
    Order order = findOrder();
    System.out.print("Product ID to remove: ");
    Product product = store.findProduct(scanner.nextLine());
    order.removeItem(product.getId());
    System.out.println("Removed " + product.getName()
            + " from " + order.getOrderId() + ".");
}

private static void viewOrder() {
    Order order = findOrder();
    System.out.println("--- Order " + order.getOrderId() + " ---");
    System.out.println("Customer: " + order.getCustomerName());
    System.out.println("Status: " + order.getStatus().getLabel());
    System.out.println("Items:");
    if (order.getItems().isEmpty()) {
        System.out.println("  (empty)");
    } else {
        for (OrderItem item : order.getItems()) {
            System.out.printf("  %s | %s | x%d | %.2f EGP%n",
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    item.getQuantity(),
                    item.getTotal());
        }
    }
    System.out.printf("Total: %.2f EGP%n", order.calculateTotal());
    if (order.getPaymentMethod() != null) {
        System.out.println("Paid with: " + order.getPaymentMethod().getName());
        System.out.printf("Payment fee: %.2f EGP%n", order.getPaymentFee());
        System.out.printf("Amount charged: %.2f EGP%n", order.getAmountPaid());
    }
}

private static void payOrder() {
    Order order = findOrder();
    System.out.println("Choose payment method:");
    System.out.println("  1. Cash on Delivery");
    System.out.println("  2. Card");
    System.out.println("  3. Wallet");
    System.out.print("Choice: ");
    int choice = readInt("Choice: ");

    PaymentMethod method;
    switch (choice) {
        case 1:
            method = new CashOnDelivery();
            break;
        case 2: {
            System.out.print("Card holder name: ");
            String holder = scanner.nextLine();
            System.out.print("Card number (16 digits): ");
            String number = scanner.nextLine();
            double limit = readDouble("Available limit: ");
            method = new CardPayment(holder, number, limit);
            break;
        }
        case 3: {
            System.out.print("Wallet phone number (11 digits, starts with 01): ");
            String phone = scanner.nextLine();
            double balance = readDouble("Wallet balance: ");
            method = new WalletPayment(phone, balance);
            break;
        }
        default:
            throw new IllegalArgumentException("Invalid payment choice: " + choice);
    }

    if (order.pay(method)) {
        System.out.println("Payment accepted. Order "
                + order.getOrderId() + " is now " + order.getStatus().getLabel() + ".");
    } else {
        System.out.println("Payment declined. Order remains PENDING.");
    }
}

private static void shipOrder() {
    Order order = findOrder();
    order.ship();
    System.out.println("Order " + order.getOrderId()
            + " is now " + order.getStatus().getLabel() + ".");
}

private static void deliverOrder() {
    Order order = findOrder();
    order.deliver();
    System.out.println("Order " + order.getOrderId()
            + " is now " + order.getStatus().getLabel() + ".");
}

private static void cancelOrder() {
    Order order = findOrder();
    double refund = order.cancel();
    System.out.printf("Order %s cancelled. Refund: %.2f EGP%n",
            order.getOrderId(), refund);
}

private static void listOrders() {
    List<Order> orders = store.getAllOrders();
    if (orders.isEmpty()) {
        System.out.println("No orders yet.");
        return;
    }
    for (Order order : orders) {
        System.out.printf("%s | %s | %s | %.2f EGP%n",
                order.getOrderId(),
                order.getCustomerName(),
                order.getStatus().getLabel(),
                order.calculateTotal());
    }
}

private static Order findOrder() {
    System.out.print("Order ID: ");
    return store.findOrder(scanner.nextLine());
}


private static int readInt(String prompt) {
    System.out.print(prompt);
    String line;
    try {
        line = scanner.nextLine();
    } catch (NoSuchElementException e) {
        throw new IllegalArgumentException("Input closed.");
    }
    try {
        return Integer.parseInt(line.trim());
    } catch (NumberFormatException e) {
        throw new IllegalArgumentException("Please enter a valid whole number.");
    }
}

private static double readDouble(String prompt) {
    System.out.print(prompt);
    try {
        return Double.parseDouble(scanner.nextLine().trim());
    } catch (NumberFormatException e) {
        throw new IllegalArgumentException("Please enter a valid number.");
    }
}
