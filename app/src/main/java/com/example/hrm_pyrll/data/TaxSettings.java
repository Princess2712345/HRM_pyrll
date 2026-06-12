package com.example.hrm_pyrll.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class TaxSettings {

    public interface OnTaxRateChangedListener {
        void onTaxRateChanged(double newRatePercent);
    }

    private static final TaxSettings INSTANCE = new TaxSettings();
    private static final double MIN_RATE = 5.0;
    private static final double MAX_RATE = 35.0;

    private final List<OnTaxRateChangedListener> listeners = new ArrayList<>();
    private double taxRatePercent = 12.0;

    private TaxSettings() {
    }

    public static TaxSettings getInstance() {
        return INSTANCE;
    }

    public void addListener(OnTaxRateChangedListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(OnTaxRateChangedListener listener) {
        listeners.remove(listener);
    }

    public double getTaxRatePercent() {
        return taxRatePercent;
    }

    public double getTaxRate() {
        return taxRatePercent / 100.0;
    }

    public void setTaxRatePercent(double percent) {
        double previous = taxRatePercent;
        taxRatePercent = Math.max(MIN_RATE, Math.min(MAX_RATE, percent));
        if (Double.compare(previous, taxRatePercent) != 0) {
            notifyListeners();
        }
    }

    public double getMinRate() {
        return MIN_RATE;
    }

    public double getMaxRate() {
        return MAX_RATE;
    }

    public String formatRate() {
        return String.format(Locale.getDefault(), "%.0f%%", taxRatePercent);
    }

    public void resetToDefaults() {
        setTaxRatePercent(12.0);
    }

    private void notifyListeners() {
        for (OnTaxRateChangedListener listener : new ArrayList<>(listeners)) {
            listener.onTaxRateChanged(taxRatePercent);
        }
    }
}
