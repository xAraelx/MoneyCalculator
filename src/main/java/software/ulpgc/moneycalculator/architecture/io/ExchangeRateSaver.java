package software.ulpgc.moneycalculator.architecture.io;

import software.ulpgc.moneycalculator.architecture.model.ExchangeRate;
import java.time.LocalDate;
import software.ulpgc.moneycalculator.architecture.model.Currency;

public interface ExchangeRateSaver {
    void saveExchangeRate(ExchangeRate exchangeRate);
    boolean isSavedExchangeRate(Currency from, Currency to, LocalDate date);
}
