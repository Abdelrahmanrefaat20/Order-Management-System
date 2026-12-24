package Product;

public class BulkProduct extends Product {
    private final int bulkThreshold;
    private final int discountPercent;

    public BulkProduct(String id, String name, double basePrice, int bulkThreshold, int discountPercent) {
        super(id, name, basePrice);
        if (bulkThreshold < 2) {
            throw new IllegalArgumentException("Bulk threshold must be at least 2.");
        }
        if (discountPercent <= 0 || discountPercent > 50) {
            throw new IllegalArgumentException("Discount percent must be greater than 0 and at most 50.");
        }

        this.bulkThreshold = bulkThreshold;
        this.discountPercent = discountPercent;
    }

    @Override
    public double calculateItemTotal(int quantity) {
        validateQuantity(quantity);
        double price= getBasePrice()* quantity;
        if (quantity>=bulkThreshold){
            price = price - (price * discountPercent / 100.0);
        }

        return price;
    }

    @Override
    public String getPricingNote() {
            return discountPercent + "% off when buying " + bulkThreshold + " or more";
    }
}
