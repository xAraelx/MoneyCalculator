package software.ulpgc.moneycalculator.architecture.exceptions;

public class InvalidMoneyInputException extends RuntimeException {
    public InvalidMoneyInputException(String message) {
        super(message);
    }
}
