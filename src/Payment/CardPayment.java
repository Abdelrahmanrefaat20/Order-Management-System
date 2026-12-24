package Payment;

public class CardPayment implements PaymentMethod {
    private final String cardHolderName , cardNumber;
    private final double availableLimit;

    public CardPayment(String cardHolderName, String cardNumber, double availableLimit) {
        if (cardHolderName == null || cardHolderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Card holder name must not be null or blank.");
        }
        if (cardNumber == null || !cardNumber.matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must be exactly 16 digits.");
        }
        if (availableLimit < 0) {
            throw new IllegalArgumentException("Spending limit must be 0 or more.");
        }
        this.cardHolderName = cardHolderName;
        this.cardNumber = cardNumber;
        this.availableLimit = availableLimit;
    }

    @Override
    public String getName() {
        return "Card ending " + cardNumber.substring(12);
    }

    @Override
    public double calculateFee(double orderTotal) {
        return 0.02*orderTotal;
    }

    @Override
    public boolean pay(double amount) {
        return amount <= availableLimit;
    }
}
