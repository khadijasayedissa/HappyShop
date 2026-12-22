package ci553.happyshop.catalogue.exception;

// Thrown at checkout when the trolley total is below the minimum payment
public class UnderMinimumPaymentException extends Exception {

    public UnderMinimumPaymentException(String message) {
        super(message);
    }
}