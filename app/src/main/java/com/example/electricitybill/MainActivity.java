package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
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
    private TextView tvRebate, tvTotal, tvFinal, tvMonthError;
    private View cardResult;
    private ScrollView scrollMain;
    private DbHelper db;
    private long editId = 0;
    private int savedMonth = -1;
    private boolean isEditScreen;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        editId = getIntent().getLongExtra("id", 0);
        boolean editing = editId != 0;
        isEditScreen = editing;
        setPage(R.layout.activity_main,
                editing ? "Edit Bill" : getString(R.string.app_name), editing);

        db = new DbHelper(this);
        spMonth = findViewById(R.id.spMonth);
        etUnit = findViewById(R.id.etUnit);
        tilUnit = findViewById(R.id.tilUnit);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        tvMonthError = findViewById(R.id.tvMonthError);
        cardResult = findViewById(R.id.cardResult);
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
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        etUnit.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { tilUnit.setError(null); }
            @Override public void afterTextChanged(Editable s) { }
        });

        showRebate(0);
        sbRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int value, boolean fromUser) { showRebate(value); }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });

        Button btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> calculateAndSave());
        findViewById(R.id.btnList).setOnClickListener(v -> startActivity(new Intent(this, ListActivity.class)));
        findViewById(R.id.btnAbout).setOnClickListener(v -> startActivity(new Intent(this, AboutActivity.class)));

        if (editing) {
            ((TextView) findViewById(R.id.tvHeaderTitle)).setText("Edit your bill");
            ((TextView) findViewById(R.id.tvHeaderSub)).setText("Change the details, then tap Calculate & Update.");
            btnSave.setText("Calculate & Update");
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

    private void calculateAndSave() {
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
        b.month = spMonth.getSelectedItemPosition() - 1;
        // Update when editing, or when the same month is calculated again on this screen
        b.id = (isEditScreen || b.month == savedMonth) ? editId : 0;
        b.unit = unit;
        b.rebate = sbRebate.getProgress();
        b.total = BillCalculator.totalCharges(unit);
        b.finalCost = BillCalculator.finalCost(b.total, b.rebate);

        tvTotal.setText(BillCalculator.money(b.total));
        tvFinal.setText(BillCalculator.money(b.finalCost));
        cardResult.setVisibility(View.VISIBLE);
        scrollMain.post(() -> scrollMain.smoothScrollTo(0, cardResult.getTop()));

        boolean saved = db.save(b);
        if (saved) {
            editId = b.id;
            savedMonth = b.month;
        }
        Toast.makeText(this, saved ? "Record saved" : "Failed to save record", Toast.LENGTH_SHORT).show();
    }
}
