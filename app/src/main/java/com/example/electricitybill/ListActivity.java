package com.example.electricitybill;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class ListActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setPage(R.layout.activity_list, "Saved Bills", true);
    }

    @Override
    protected void onResume() { // reload after edit or delete
        super.onResume();
        List<Bill> bills = new DbHelper(this).getAll();
        ListView list = findViewById(R.id.listView);
        list.setEmptyView(findViewById(R.id.tvEmpty));
        list.setAdapter(new BillAdapter(this, bills));
        list.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("id", bills.get(position).id);
            startActivity(intent);
        });
    }

    // Each row shows the month and final cost only
    private static class BillAdapter extends ArrayAdapter<Bill> {
        BillAdapter(Context context, List<Bill> bills) {
            super(context, 0, bills);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_bill, parent, false);
            }
            Bill b = getItem(position);
            ((TextView) convertView.findViewById(R.id.tvMonth)).setText(Bill.MONTHS[b.month]);
            ((TextView) convertView.findViewById(R.id.tvCost)).setText(BillCalculator.money(b.finalCost));
            return convertView;
        }
    }
}
