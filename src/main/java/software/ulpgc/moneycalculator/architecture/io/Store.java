package software.ulpgc.moneycalculator.architecture.io;

import software.ulpgc.moneycalculator.architecture.model.Currency;
import software.ulpgc.moneycalculator.architecture.model.ExchangeRate;
import java.time.LocalDate;
import java.util.List;

public class Store extends Storer {

    private final CurrencyLoader externalCurrencyLoader;
    private final ExchangeRateLoader externalExchangeRateLoader;
    private final Storer internalStorer;

    public Store(CurrencyLoader externalCurrencyLoader, ExchangeRateLoader externalExchangeRateLoader, Storer internalStorer) {
        this.externalCurrencyLoader = externalCurrencyLoader;
        this.externalExchangeRateLoader = externalExchangeRateLoader;
        this.internalStorer = internalStorer;
    }

    @Override
    public List<Currency> loadAllCurrencies() {
        if (isSavedCurrency()) {
            return internalStorer.loadAllCurrencies();
        }
        List<Currency> currencies = externalCurrencyLoader.loadAllCurrencies();
        saveAllCurrency(currencies);
        return currencies;
    }

    @Override
    public void saveAllCurrency(List<Currency> currency) {
        internalStorer.saveAllCurrency(currency);
    }

    @Override
    public boolean isSavedCurrency() {
        return internalStorer.isSavedCurrency();
    }

    @Override
    public ExchangeRate loadExchangeRate(Currency from, Currency to, LocalDate date) {
        if(isSavedExchangeRate(from, to, date)) {
            return internalStorer.loadExchangeRate(from, to, date);
        }
        ExchangeRate exchangeRate = externalExchangeRateLoader.loadExchangeRate(from, to, date);
        saveExchangeRate(exchangeRate);
        return exchangeRate;
    }

    @Override
    public void saveExchangeRate(ExchangeRate exchangeRate) {
        internalStorer.saveExchangeRate(exchangeRate);
    }

    @Override
    public boolean isSavedExchangeRate(Currency from, Currency to, LocalDate date) {
        return internalStorer.isSavedExchangeRate(from, to, date);
    }
}
