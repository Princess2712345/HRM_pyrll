package com.example.hrm_pyrll.ui.admin.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hrm_pyrll.R;
import com.example.hrm_pyrll.data.PayrollCalculator;
import com.example.hrm_pyrll.data.PayrollData;
import com.example.hrm_pyrll.data.PayrollEmployee;
import com.example.hrm_pyrll.data.TaxSettings;
import com.example.hrm_pyrll.ui.admin.AdminUiHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.slider.Slider;

public class TaxContributionsFragment extends Fragment {

    private TaxSettings taxSettings;
    private double draftRate;
    private boolean updatingUi;

    private TextView tvCurrentRate;
    private TextView tvPreviewEmployees;
    private TextView tvPreviewGross;
    private TextView tvPreviewTax;
    private TextView tvPreviewTaxLabel;
    private EditText etTaxRate;
    private Slider sliderTaxRate;

    public TaxContributionsFragment() {
        super(R.layout.fragment_tax_contributions);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        taxSettings = TaxSettings.getInstance();
        draftRate = taxSettings.getTaxRatePercent();

        AdminUiHelper.bindHeaderWithBack(this, view, R.string.tax_contributions_title, R.string.tax_contributions_subtitle);

        tvCurrentRate = view.findViewById(R.id.tv_current_tax_rate);
        tvPreviewEmployees = view.findViewById(R.id.tv_preview_employees);
        tvPreviewGross = view.findViewById(R.id.tv_preview_gross);
        tvPreviewTax = view.findViewById(R.id.tv_preview_tax);
        tvPreviewTaxLabel = view.findViewById(R.id.tv_preview_tax_label);
        etTaxRate = view.findViewById(R.id.et_tax_rate);
        sliderTaxRate = view.findViewById(R.id.slider_tax_rate);
        MaterialButton btnDecrease = view.findViewById(R.id.btn_decrease_tax);
        MaterialButton btnIncrease = view.findViewById(R.id.btn_increase_tax);
        MaterialButton btnSave = view.findViewById(R.id.btn_save_tax_rate);

        sliderTaxRate.setValue((float) draftRate);
        syncUi();

        sliderTaxRate.addOnChangeListener((slider, value, fromUser) -> {
            if (fromUser) {
                draftRate = value;
                syncUi();
            }
        });

        btnDecrease.setOnClickListener(v -> adjustRate(-1));
        btnIncrease.setOnClickListener(v -> adjustRate(1));

        etTaxRate.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (updatingUi || s.length() == 0) {
                    return;
                }
                try {
                    draftRate = clampRate(Double.parseDouble(s.toString()));
                    syncUi();
                } catch (NumberFormatException ignored) {
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnSave.setOnClickListener(v -> {
            taxSettings.setTaxRatePercent(draftRate);
            Toast.makeText(requireContext(), R.string.tax_rate_saved, Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
        });
    }

    private void adjustRate(double delta) {
        draftRate = clampRate(draftRate + delta);
        syncUi();
    }

    private double clampRate(double rate) {
        return Math.max(taxSettings.getMinRate(), Math.min(taxSettings.getMaxRate(), rate));
    }

    private void syncUi() {
        updatingUi = true;
        draftRate = clampRate(draftRate);

        tvCurrentRate.setText(String.format("%.0f%%", draftRate));
        sliderTaxRate.setValue((float) draftRate);
        etTaxRate.setText(String.valueOf((int) draftRate));

        String draftLabel = String.format("%.0f%%", draftRate);
        tvPreviewTaxLabel.setText(getString(R.string.tax_deduction_rate, draftLabel));

        PayrollData payrollData = PayrollData.getInstance();
        double gross = 0;
        double tax = 0;
        int count = 0;
        double previewRate = draftRate / 100.0;
        for (PayrollEmployee employee : payrollData.getSelectedEmployees()) {
            gross += employee.monthlySalary;
            tax += employee.monthlySalary * previewRate;
            count++;
        }

        tvPreviewEmployees.setText(String.valueOf(count));
        tvPreviewGross.setText(PayrollCalculator.formatCurrency(gross));
        tvPreviewTax.setText(PayrollCalculator.formatCurrency(tax));

        updatingUi = false;
    }
}
