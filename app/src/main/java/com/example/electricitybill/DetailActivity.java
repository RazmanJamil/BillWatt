package com.example.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

public class DetailActivity extends BaseActivity {
    private long id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setPage(R.layout.activity_detail, "Bill Detail", true);
        id = getIntent().getLongExtra("id", 0);

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra("id", id);
            startActivity(intent);
        });
        findViewById(R.id.btnDelete).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Delete record")
                .setMessage("Are you sure you want to delete this bill?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    new DbHelper(this).delete(id);
                    Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        Bill b = new DbHelper(this).get(id);
        if (b == null) {
            finish();
            return;
        }
        ((TextView) findViewById(R.id.tvFinal)).setText(BillCalculator.money(b.finalCost));
        ((TextView) findViewById(R.id.tvMonth)).setText(Bill.MONTHS[b.month]);
        ((TextView) findViewById(R.id.tvUnit)).setText(b.unit + " kWh");
        ((TextView) findViewById(R.id.tvTotal)).setText(BillCalculator.money(b.total));
        ((TextView) findViewById(R.id.tvRebate)).setText(b.rebate + "%");
    }
}
