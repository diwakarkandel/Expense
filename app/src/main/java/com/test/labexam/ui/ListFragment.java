package com.test.labexam.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.test.labexam.R;
import com.test.labexam.data.Expense;
import java.util.ArrayList;

public class ListFragment extends Fragment {
    private ExpenseViewModel viewModel;
    private ExpenseAdapter adapter;
    private boolean isTwoPane;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(requireActivity()).get(ExpenseViewModel.class);
        isTwoPane = requireActivity().findViewById(R.id.detail_container) != null;

        TextView tvTotal = view.findViewById(R.id.tv_total_amount);
        RecyclerView rvExpenses = view.findViewById(R.id.rv_expenses);
        FloatingActionButton fabAdd = view.findViewById(R.id.fab_add_expense);

        adapter = new ExpenseAdapter(new ArrayList<>(), null, isTwoPane, expense -> {
            viewModel.selectExpense(expense);
            if (!isTwoPane) {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.main_container, new DetailFragment())
                        .addToBackStack(null)
                        .commit();
            }
        });

        rvExpenses.setLayoutManager(new LinearLayoutManager(getContext()));
        rvExpenses.setAdapter(adapter);
        rvExpenses.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));

        viewModel.getExpenses().observe(getViewLifecycleOwner(), expenses -> {
            adapter.updateData(expenses, viewModel.getSelectedExpense().getValue());
        });

        viewModel.getSelectedExpense().observe(getViewLifecycleOwner(), selected -> {
            adapter.updateData(viewModel.getExpenses().getValue(), selected);
        });

        viewModel.getTotalAmount().observe(getViewLifecycleOwner(), total -> {
            tvTotal.setText(getString(R.string.total_format, String.valueOf(total)));
        });

        fabAdd.setOnClickListener(v -> showExpenseDialog(null));
    }

    private void showExpenseDialog(Expense expense) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_expense, null);
        TextInputEditText etAmount = dialogView.findViewById(R.id.et_amount);
        TextInputEditText etCategory = dialogView.findViewById(R.id.et_category);
        TextInputEditText etDate = dialogView.findViewById(R.id.et_date);
        TextInputEditText etNote = dialogView.findViewById(R.id.et_note);

        if (expense != null) {
            etAmount.setText(String.valueOf(expense.getAmount()));
            etCategory.setText(expense.getCategory());
            etDate.setText(expense.getDate());
            etNote.setText(expense.getNote());
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(expense == null ? R.string.add_expense : R.string.btn_edit)
                .setView(dialogView)
                .setPositiveButton(R.string.btn_save, (dialog, which) -> {
                    String amountStr = etAmount.getText().toString();
                    double amount = amountStr.isEmpty() ? 0 : Double.parseDouble(amountStr);
                    String category = etCategory.getText().toString();
                    String date = etDate.getText().toString();
                    String note = etNote.getText().toString();

                    if (expense == null) {
                        viewModel.addExpense(new Expense(amount, category, date, note));
                    } else {
                        viewModel.updateExpense(new Expense(expense.getId(), amount, category, date, note));
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
