package com.test.labexam.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.test.labexam.R;
import com.test.labexam.data.Expense;
import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {
    private List<Expense> expenses;
    private Expense selectedExpense;
    private final boolean isTwoPane;
    private final OnExpenseClickListener listener;

    public interface OnExpenseClickListener {
        void onExpenseClick(Expense expense);
    }

    public ExpenseAdapter(List<Expense> expenses, Expense selectedExpense, boolean isTwoPane, OnExpenseClickListener listener) {
        this.expenses = expenses;
        this.selectedExpense = selectedExpense;
        this.isTwoPane = isTwoPane;
        this.listener = listener;
    }

    public void updateData(List<Expense> newExpenses, Expense newSelected) {
        this.expenses = newExpenses;
        this.selectedExpense = newSelected;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenses.get(position);
        boolean isSelected = isTwoPane && selectedExpense != null && selectedExpense.getId().equals(expense.getId());
        holder.bind(expense, isSelected);
        holder.itemView.setOnClickListener(v -> listener.onExpenseClick(expense));
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvCategory;
        private final TextView tvAmount;
        private final TextView tvDate;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tv_item_category);
            tvAmount = itemView.findViewById(R.id.tv_item_amount);
            tvDate = itemView.findViewById(R.id.tv_item_date);
        }

        public void bind(Expense expense, boolean isSelected) {
            tvCategory.setText(expense.getCategory());
            tvAmount.setText(itemView.getContext().getString(R.string.amount_format, String.valueOf(expense.getAmount())));
            tvDate.setText(expense.getDate());

            if (isSelected) {
                itemView.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.highlight));
            } else {
                itemView.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), android.R.color.transparent));
            }
        }
    }
}
