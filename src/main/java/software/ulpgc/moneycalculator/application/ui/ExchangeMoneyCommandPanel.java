package software.ulpgc.moneycalculator.application.ui;

import software.ulpgc.moneycalculator.architecture.control.ExchangeMoneyCommand;
import software.ulpgc.moneycalculator.architecture.exceptions.InvalidMoneyInputException;
import software.ulpgc.moneycalculator.architecture.io.Storer;
import software.ulpgc.moneycalculator.architecture.model.Currency;
import software.ulpgc.moneycalculator.architecture.model.Money;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

public class ExchangeMoneyCommandPanel extends CommandPanel {
    private final SupplierComboBox<Currency> fromSupplierComboBox;
    private final JTextField moneyInputField;
    private final JTextField moneyOutputField;
    private final ExchangeMoneyCommand command;

    public ExchangeMoneyCommandPanel(Storer storer) {
        super(storer);
        List<Currency> currencies = storer.loadAllCurrencies();

        setLayout(new BorderLayout());
        LocalDateSupplierCalendar localDateSupplierCalendar  = new LocalDateSupplierCalendar(true);
        this.add(localDateSupplierCalendar, BorderLayout.NORTH);
        JPanel midPanel = new JPanel(new GridBagLayout());
        this.add(new JPanel(new BorderLayout()).add(midPanel), BorderLayout.CENTER);
        fromSupplierComboBox = SupplierComboBox.createWith(currencies, new Font("Segos UI", Font.PLAIN, 12));
        midPanel.add(fromSupplierComboBox);
        moneyInputField = moneyInputField();
        midPanel.add(moneyInputField);
        SupplierComboBox<Currency> toCurrencyComboBox = SupplierComboBox.createWith(currencies, new Font("Segos UI", Font.PLAIN, 12));
        midPanel.add(toCurrencyComboBox);
        moneyOutputField = moneyOutputField();
        midPanel.add(moneyOutputField);

        command = new ExchangeMoneyCommand(this::inputMoney,
                localDateSupplierCalendar,
                toCurrencyComboBox,
                this::showOutputMoney,
                storer);

        command.execute();
    }

    private void showOutputMoney(Money money) {
        moneyOutputField.setText(Double.toString(money.amount()));
        updateSizeBox(moneyOutputField);
    }

    private void updateSizeBox(JTextField textField) {
        int newWidth = (textField.getText().length() * 10)+10;
        textField.setPreferredSize(new Dimension(Math.min(newWidth, 300), textField.getPreferredSize().height));
        revalidate();
    }

    private Money inputMoney() {
        String moneyInput = moneyInputField.getText().replace("[ _]", "").replace(",", ".");
        try{
            validateMoneyInput(moneyInput);
        }catch (Exception e) {
            System.err.println(e.getMessage());
            JOptionPane.showMessageDialog(
                    this,e.getMessage(),
                    "Error",JOptionPane.ERROR_MESSAGE
            );
            return new Money(0.0, fromSupplierComboBox.get());
        }
        if(moneyInput.isBlank()) return new Money(0.0, fromSupplierComboBox.get());
        return new Money(Double.parseDouble(moneyInput), fromSupplierComboBox.get());
    }

    private void validateMoneyInput(String moneyInput) {
        if (moneyInput.length() - moneyInput.replace(".", "").length() > 1) {
            throw new InvalidMoneyInputException("Invalid money input");

        }
    }

    private JTextField moneyOutputField() {
        JTextField field = new JTextField("0");
        field.setFont(new Font("Segoe UI", Font.BOLD, 14));
        field.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        field.setEditable(false);
        return field;
    }

    private JTextField moneyInputField() {
        JTextField field = new JTextField("100");
        field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        field.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                command.execute();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                command.execute();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                command.execute();
            }
        });
        return field;
    }
}
