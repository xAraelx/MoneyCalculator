package software.ulpgc.moneycalculator.architecture.model;

public record Currency (String code, String name, String symbol) {
    @Override
    public String toString () {
        if (symbol.isEmpty()) return code + ": " + name;
        return code + " ( " + symbol +" ) :" + name;
    }
}
