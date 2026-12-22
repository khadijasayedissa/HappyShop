package ci553.happyshop.catalogue.exception;

// thrown at checkout when too many of one prodcut are ordered
public class
ExcessiveOrderQuantityException extends Exception {
    public ExcessiveOrderQuantityException(String message) {
        super(message);
    }
}

