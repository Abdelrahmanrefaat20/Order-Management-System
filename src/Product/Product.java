package Product;

public abstract class Product {

    private final String id , name;
    private final double basePrice;

    public Product(String id, String name, double basePrice) {
        if (id==null || id.trim().isEmpty())  throw new IllegalArgumentException("Product.Product id must not be null or blank.");
        if (name==null || name.trim().isEmpty())  throw new IllegalArgumentException("Product.Product name must not be null or blank.");
        if (basePrice<= 0 ) throw new IllegalArgumentException("Base price must be greater than 0.");
        this.id = id;
        this.name = name;
        this.basePrice = basePrice;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public abstract double calculateItemTotal(int quantity);
    public abstract String getPricingNote();
    protected void validateQuantity(int quantity){
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
    }



}
