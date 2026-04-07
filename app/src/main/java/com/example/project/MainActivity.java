package com.example.project;
// Keep your actual package name

import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ArrayList<String> transactionList = new ArrayList<>();
    private TransactionAdapter adapter;
    private double totalBalance = 0.0;
    private TextView tvBalance;
    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvBalance = findViewById(R.id.tvBalance);
        recyclerView = findViewById(R.id.recyclerView);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter(transactionList);
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> showAddDialog());
    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Transaction (₹)");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 20, 60, 20);

        final EditText inputAmount = new EditText(this);
        inputAmount.setHint("Amount (e.g., 500 or -500)");
        inputAmount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
        layout.addView(inputAmount);

        final EditText inputCategory = new EditText(this);
        inputCategory.setHint("Category (e.g., Food, Salary)");
        layout.addView(inputCategory);

        builder.setView(layout);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String amountStr = inputAmount.getText().toString();
            String category = inputCategory.getText().toString();

            if (!amountStr.isEmpty() && !category.isEmpty()) {
                double amount = Double.parseDouble(amountStr);

                // 1. Update Balance Logic (Rupee Symbol)
                totalBalance += amount;
                tvBalance.setText(String.format("₹%.2f", totalBalance));

                // Text color logic: Red if negative, White if positive
                tvBalance.setTextColor(totalBalance < 0 ? Color.RED : Color.WHITE);

                // 2. Add to List Logic (Rupee Symbol)
                String type = (amount >= 0) ? "[INCOME]" : "[EXPENSE]";
                String entry = type + " " + category + ": ₹" + Math.abs(amount);

                transactionList.add(0, entry);
                adapter.notifyItemInserted(0);
                recyclerView.scrollToPosition(0);
            } else {
                Toast.makeText(MainActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {
        private ArrayList<String> mData;
        TransactionAdapter(ArrayList<String> data) { this.mData = data; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            String item = mData.get(position);
            holder.textView.setText(item);

            // Set text color for the list items
            if (item.contains("[EXPENSE]")) {
                holder.textView.setTextColor(Color.RED);
            } else {
                holder.textView.setTextColor(Color.parseColor("#2E7D32")); // Dark Green
            }
        }

        @Override
        public int getItemCount() { return mData.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView textView;
            ViewHolder(View v) {
                super(v);
                textView = v.findViewById(android.R.id.text1);
            }
        }
    }
}
