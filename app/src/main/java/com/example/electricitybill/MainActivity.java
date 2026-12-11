package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends BaseActivity {
    private Spinner spMonth;
    private TextInputEditText etUnit;
    private TextInputLayout tilUnit;
    private SeekBar sbRebate;
    private TextView tvRebate, tvMonthError, tvTotal, tvFinal, tvRebateLabel, tvRebateAmount, tvSaveHint;
    private View cardResult;
    private LinearLayout breakdownContainer;
    private Button btnSaveBill;
    private ScrollView scrollMain;
    private DbHelper db;
    private long editId = 0;
    private boolean isEditScreen;
    private Bill pending; // the calculated bill, not saved until the user taps Save

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        editId = getIntent().getLongExtra("id", 0);
        isEditScreen = editId != 0;
        setPage(R.layout.activity_main,
                isEditScreen ? "Edit Bill" : getString(R.string.app_name), isEditScreen);

        db = new DbHelper(this);
        spMonth = findViewById(R.id.spMonth);
        etUnit = findViewById(R.id.etUnit);
        tilUnit = findViewById(R.id.tilUnit);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvMonthError = findViewById(R.id.tvMonthError);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        tvRebateLabel = findViewById(R.id.tvRebateLabel);
        tvRebateAmount = findViewById(R.id.tvRebateAmount);
        tvSaveHint = findViewById(R.id.tvSaveHint);
        cardResult = findViewById(R.id.cardResult);
        breakdownContainer = findViewById(R.id.breakdownContainer);
        btnSaveBill = findViewById(R.id.btnSaveBill);
        scrollMain = findViewById(R.id.scrollMain);

        String[] options = new String[13];
        options[0] = "Select month";
        System.arraycopy(Bill.MONTHS, 0, options, 1, 12);
        spMonth.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, options));
        spMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) tvMonthError.setVisibility(View.GONE);
                if (pending != null && position - 1 != pending.month) invalidateResult();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        etUnit.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                tilUnit.setError(null);
                invalidateResult();
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        showRebate(0);
        sbRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int value, boolean fromUser) {
                showRebate(value);
                if (fromUser) invalidateResult();
            }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });

        findViewById(R.id.btnCalc).setOnClickListener(v -> calculate());
        btnSaveBill.setOnClickListener(v -> saveBill());
        findViewById(R.id.btnList).setOnClickListener(v -> startActivity(new Intent(this, ListActivity.class)));
        findViewById(R.id.btnAbout).setOnClickListener(v -> startActivity(new Intent(this, AboutActivity.class)));

        if (isEditScreen) {
            ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Edit your bill");
            ((TextView) findViewById(R.id.tvHeaderSub)).setText("Change the details, tap Calculate, then tap Update Bill.");
            findViewById(R.id.rowNav).setVisibility(View.GONE);
            Bill b = db.get(editId);
            if (b != null && savedInstanceState == null) {
                spMonth.setSelection(b.month + 1);
                etUnit.setText(String.valueOf(b.unit));
                sbRebate.setProgress(b.rebate);
            }
        }
    }

    private void showRebate(int value) {
        tvRebate.setText(value + "%");
    }

    // Inputs changed, so the old result no longer matches them
    private void invalidateResult() {
        if (pending != null) {
            pending = null;
            cardResult.setVisibility(View.GONE);
        }
    }

    private void calculate() {
        if (spMonth.getSelectedItemPosition() == 0) {
            tvMonthError.setVisibility(View.VISIBLE);
            return;
        }
        int unit;
        try {
            unit = Integer.parseInt(String.valueOf(etUnit.getText()).trim());
        } catch (NumberFormatException e) {
            unit = 0;
        }
        if (unit < 1 || unit > 1000) {
            tilUnit.setError("Enter a whole number from 1 to 1000");
            etUnit.requestFocus();
            return;
        }

        View focus = getCurrentFocus();
        if (focus != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
        }

        Bill b = new Bill();
        b.id = isEditScreen ? editId : 0;
        b.month = spMonth.getSelectedItemPosition() - 1;
        b.unit = unit;
        b.rebate = sbRebate.getProgress();
        b.total = BillCalculator.totalCharges(unit);
        b.finalCost = BillCalculator.finalCost(b.total, b.rebate);
        pending = b;

        showResult(b);
        btnSaveBill.setEnabled(true);
        btnSaveBill.setText(isEditScreen ? "Update Bill" : "Save Bill");
        tvSaveHint.setText(isEditScreen
                ? "Changes are not saved until you tap Update Bill."
                : "Not saved yet. Tap Save Bill to keep this record.");
        cardResult.setVisibility(View.VISIBLE);
        scrollMain.post(() -> scrollMain.smoothScrollTo(0, cardResult.getTop()));
    }

    private void showResult(Bill b) {
        breakdownContainer.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (BillCalculator.Block block : BillCalculator.breakdown(b.unit)) {
            View row = inflater.inflate(R.layout.item_breakdown, breakdownContainer, false);
            ((TextView) row.findViewById(R.id.tvBlock)).setText(block.label);
            ((TextView) row.findViewById(R.id.tvCalc)).setText(
                    block.kwh + " kWh × " + block.rate + " sen");
            ((TextView) row.findViewById(R.id.tvAmount)).setText(BillCalculator.money(block.charge));
            breakdownContainer.addView(row);
        }
        tvTotal.setText(BillCalculator.money(b.total));
        double rebateAmount = BillCalculator.rebateAmount(b.total, b.rebate);
        tvRebateLabel.setText("Rebate (" + b.rebate + "%)");
        tvRebateAmount.setText((rebateAmount > 0 ? "- " : "") + BillCalculator.money(rebateAmount));
        tvFinal.setText(BillCalculator.money(b.finalCost));
    }

    private void saveBill() {
        if (pending == null) return;
        boolean saved = db.save(pending);
        if (!saved) {
            Toast.makeText(this, "Failed to save record", Toast.LENGTH_SHORT).show();
            return;
        }
        if (isEditScreen) {
            Toast.makeText(this, "Record updated", Toast.LENGTH_SHORT).show();
            finish(); // back to the detail page, which reloads in onResume
        } else {
            Toast.makeText(this, "Record saved", Toast.LENGTH_SHORT).show();
            btnSaveBill.setEnabled(false); // stops the same result being saved twice
            btnSaveBill.setText("Saved");
            tvSaveHint.setText("Saved. Tap Saved Bills below to view it, or change an input to calculate again.");
        }
    }
}
