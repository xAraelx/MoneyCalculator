package software.ulpgc.moneycalculator.architecture.io;

import software.ulpgc.moneycalculator.architecture.model.ExchangeRate;

import java.time.LocalDate;
import software.ulpgc.moneycalculator.architecture.model.Currency;

public interface ExchangeRateLoader {
    ExchangeRate loadExchangeRate(Currency from, Currency to, LocalDate date);
}
