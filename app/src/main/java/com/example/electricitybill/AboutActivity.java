package com.example.electricitybill;

import android.content.Intent;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

public class AboutActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setPage(R.layout.activity_about, "About", true);

        // student_info holds three lines: Name, Student ID, Course
        String[] lines = getString(R.string.student_info).split("\n");
        TextView tvName = findViewById(R.id.tvName);
        TextView tvId = findViewById(R.id.tvStudentId);
        TextView tvCourse = findViewById(R.id.tvCourse);
        if (lines.length >= 3) {
            tvName.setText(lines[0].replace("Name:", "").trim());
            tvId.setText(lines[1].trim());
            tvCourse.setText(lines[2].trim());
        } else {
            tvName.setText(getString(R.string.student_info));
        }

        TextView tvUrl = findViewById(R.id.tvUrl);
        tvUrl.setPaintFlags(tvUrl.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        tvUrl.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.website_url))));
            } catch (android.content.ActivityNotFoundException e) {
                Toast.makeText(this, "No browser found", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
