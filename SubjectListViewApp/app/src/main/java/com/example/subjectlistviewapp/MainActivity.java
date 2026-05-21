package com.example.subjectlistviewapp;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText edtSubject;
    Button btnAdd, btnClear;
    TextView tvTotal;
    ListView listViewSubjects;

    ArrayList<Subject> subjectList;
    SubjectAdapter subjectAdapter;

    DatabaseHelper databaseHelper;

    int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtSubject = findViewById(R.id.edtSubject);
        btnAdd = findViewById(R.id.btnAdd);
        btnClear = findViewById(R.id.btnClear);
        tvTotal = findViewById(R.id.tvTotal);
        listViewSubjects = findViewById(R.id.listViewSubjects);

        databaseHelper = new DatabaseHelper(this);

        subjectList = new ArrayList<>();
        subjectAdapter = new SubjectAdapter();

        listViewSubjects.setAdapter(subjectAdapter);

        loadSubjectsFromSQLite();

        btnAdd.setOnClickListener(view -> addSubject());

        btnClear.setOnClickListener(view -> confirmClearAll());

        listViewSubjects.setOnItemClickListener((parent, view, position, id) -> {
            selectedPosition = position;
            subjectAdapter.notifyDataSetChanged();

            Subject subject = subjectList.get(position);

            Toast.makeText(
                    MainActivity.this,
                    "Bạn đã chọn môn học: " + subject.getName(),
                    Toast.LENGTH_SHORT
            ).show();

            // Bước sau mình sẽ nâng cấp chỗ này:
            // Bấm vào môn học sẽ chuyển sang màn hình chi tiết môn học.
        });

        listViewSubjects.setOnItemLongClickListener((parent, view, position, id) -> {
            Subject subject = subjectList.get(position);
            confirmDeleteSubject(subject);
            return true;
        });
    }

    private void loadSubjectsFromSQLite() {
        subjectList.clear();

        Cursor cursor = databaseHelper.getAllSubjects();

        if (cursor != null && cursor.getCount() > 0) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SUBJECT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SUBJECT_NAME));

                subjectList.add(new Subject(id, name));
            }
        }

        if (cursor != null) {
            cursor.close();
        }

        subjectAdapter.notifyDataSetChanged();
        updateTotal();
    }

    private void addSubject() {
        String subjectName = edtSubject.getText().toString().trim();

        if (subjectName.isEmpty()) {
            Toast.makeText(
                    this,
                    "Vui lòng nhập tên môn học hợp lệ",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        boolean inserted = databaseHelper.addSubject(subjectName);

        if (inserted) {
            edtSubject.setText("");
            edtSubject.requestFocus();

            selectedPosition = -1;

            loadSubjectsFromSQLite();

            Toast.makeText(
                    this,
                    "Đã thêm môn học: " + subjectName,
                    Toast.LENGTH_SHORT
            ).show();
        } else {
            Toast.makeText(
                    this,
                    "Môn học này đã có hoặc không thể thêm",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void confirmDeleteSubject(Subject subject) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xóa môn học");
        builder.setMessage("Bạn có muốn xóa môn học \"" + subject.getName() + "\" không?");

        builder.setPositiveButton("Xóa", (dialog, which) -> {
            boolean deleted = databaseHelper.deleteSubject(subject.getId());

            if (deleted) {
                selectedPosition = -1;
                loadSubjectsFromSQLite();

                Toast.makeText(
                        this,
                        "Đã xóa môn học: " + subject.getName(),
                        Toast.LENGTH_SHORT
                ).show();
            } else {
                Toast.makeText(
                        this,
                        "Không thể xóa môn học",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());

        builder.show();
    }

    private void confirmClearAll() {
        if (subjectList.isEmpty()) {
            Toast.makeText(
                    this,
                    "Danh sách môn học đang trống",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Xác nhận xóa");
        builder.setMessage("Bạn có chắc chắn muốn xóa tất cả môn học không?");

        builder.setPositiveButton("Xóa tất cả", (dialog, which) -> clearAllSubjects());

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss());

        builder.show();
    }

    private void clearAllSubjects() {
        databaseHelper.deleteAllSubjects();

        selectedPosition = -1;

        loadSubjectsFromSQLite();

        Toast.makeText(
                this,
                "Đã xóa tất cả môn học",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void updateTotal() {
        tvTotal.setText("Tổng số môn học: " + subjectList.size());
    }

    class SubjectAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return subjectList.size();
        }

        @Override
        public Object getItem(int position) {
            return subjectList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return subjectList.get(position).getId();
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(MainActivity.this)
                        .inflate(R.layout.item_subject, parent, false);
            }

            TextView tvIndex = convertView.findViewById(R.id.tvIndex);
            TextView tvSubjectName = convertView.findViewById(R.id.tvSubjectName);

            Subject subject = subjectList.get(position);

            tvIndex.setText(String.valueOf(position + 1));
            tvSubjectName.setText(subject.getName());

            if (position == selectedPosition) {
                convertView.setBackgroundResource(R.drawable.bg_item_subject_selected);
            } else {
                convertView.setBackgroundResource(R.drawable.bg_item_subject);
            }

            return convertView;
        }
    }
}