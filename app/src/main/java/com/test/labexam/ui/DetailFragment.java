package com.test.labexam.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.textfield.TextInputEditText;
import com.test.labexam.R;
import com.test.labexam.data.Expense;

public class DetailFragment extends Fragment {
    private ExpenseViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(requireActivity()).get(ExpenseViewModel.class);

        TextView tvAmount = view.findViewById(R.id.tv_detail_amount);
        TextView tvCategory = view.findViewById(R.id.tv_detail_category);
        TextView tvDate = view.findViewById(R.id.tv_detail_date);
        TextView tvNote = view.findViewById(R.id.tv_detail_note);
        Button btnEdit = view.findViewById(R.id.btn_edit_expense);
        Button btnDelete = view.findViewById(R.id.btn_delete_expense);

        viewModel.getSelectedExpense().observe(getViewLifecycleOwner(), expense -> {
            if (expense != null) {
                view.setVisibility(View.VISIBLE);
                tvAmount.setText(getString(R.string.amount_format, String.valueOf(expense.getAmount())));
                tvCategory.setText(expense.getCategory());
                tvDate.setText(expense.getDate());
                tvNote.setText(expense.getNote());
            } else {
                if (requireActivity().findViewById(R.id.detail_container) == null) {
                    getParentFragmentManager().popBackStack();
                } else {
                    view.setVisibility(View.GONE);
                }
            }
        });

        btnEdit.setOnClickListener(v -> {
            Expense current = viewModel.getSelectedExpense().getValue();
            if (current != null) showExpenseDialog(current);
        });

        btnDelete.setOnClickListener(v -> {
            Expense current = viewModel.getSelectedExpense().getValue();
            if (current != null) {
                new AlertDialog.Builder(requireContext())
                        .setTitle(R.string.btn_delete)
                        .setMessage(R.string.delete_confirm)
                        .setPositiveButton(R.string.btn_delete, (dialog, which) -> viewModel.deleteExpense(current))
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
            }
        });
    }

    private void showExpenseDialog(Expense expense) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_expense, null);
        TextInputEditText etAmount = dialogView.findViewById(R.id.et_amount);
        TextInputEditText etCategory = dialogView.findViewById(R.id.et_category);
        TextInputEditText etDate = dialogView.findViewById(R.id.et_date);
        TextInputEditText etNote = dialogView.findViewById(R.id.et_note);

        etAmount.setText(String.valueOf(expense.getAmount()));
        etCategory.setText(expense.getCategory());
        etDate.setText(expense.getDate());
        etNote.setText(expense.getNote());

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.btn_edit)
                .setView(dialogView)
                .setPositiveButton(R.string.btn_save, (dialog, which) -> {
                    String amountStr = etAmount.getText().toString();
                    double amount = amountStr.isEmpty() ? 0 : Double.parseDouble(amountStr);
                    String category = etCategory.getText().toString();
                    String date = etDate.getText().toString();
                    String note = etNote.getText().toString();

                    viewModel.updateExpense(new Expense(expense.getId(), amount, category, date, note));
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
