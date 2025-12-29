package software.ulpgc.moneycalculator.application.ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Supplier;

public class SupplierComboBox<T> extends JComboBox<T> implements Supplier<T> {
    private SupplierComboBox(T[] items) {
        super(items);
    }

    public static <T> SupplierComboBox<T> createWith(List<T> items, Font font) {
        @SuppressWarnings("unchecked") SupplierComboBox<T> box = new SupplierComboBox<>((T[])items.toArray());
        box.setFont(font);
        return box;
    }

    @SuppressWarnings("unchecked")
    @Override
    public T get() {
        return (T) this.getSelectedItem();
    }
}

