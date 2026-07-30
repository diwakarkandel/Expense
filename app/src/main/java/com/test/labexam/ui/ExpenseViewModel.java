package com.test.labexam.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.test.labexam.data.Expense;
import java.util.ArrayList;
import java.util.List;

public class ExpenseViewModel extends ViewModel {
    private final SavedStateHandle state;
    private final MutableLiveData<List<Expense>> _expenses = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Expense> _selectedExpense = new MutableLiveData<>(null);
    private final MutableLiveData<Double> _totalAmount = new MutableLiveData<>(0.0);

    public ExpenseViewModel(SavedStateHandle state) {
        this.state = state;
        
        // Initial Dummy Data
        List<Expense> initialData = new ArrayList<>();
        initialData.add(new Expense(250.0, "Food", "2026-07-30", "Lunch"));
        initialData.add(new Expense(1200.0, "Transport", "2026-07-29", "Fuel"));
        initialData.add(new Expense(5000.0, "Shopping", "2026-07-28", "New Clothes"));
        
        _expenses.setValue(initialData);
        calculateTotal();

        // Restore selection
        String selectedId = state.get("selected_expense_id");
        if (selectedId != null) {
            for (Expense e : initialData) {
                if (e.getId().equals(selectedId)) {
                    _selectedExpense.setValue(e);
                    break;
                }
            }
        }
    }

    public LiveData<List<Expense>> getExpenses() { return _expenses; }
    public LiveData<Expense> getSelectedExpense() { return _selectedExpense; }
    public LiveData<Double> getTotalAmount() { return _totalAmount; }

    public void selectExpense(Expense expense) {
        _selectedExpense.setValue(expense);
        state.set("selected_expense_id", expense != null ? expense.getId() : null);
    }

    public void addExpense(Expense expense) {
        List<Expense> current = new ArrayList<>(_expenses.getValue());
        current.add(expense);
        _expenses.setValue(current);
        calculateTotal();
    }

    public void updateExpense(Expense updated) {
        List<Expense> current = new ArrayList<>(_expenses.getValue());
        for (int i = 0; i < current.size(); i++) {
            if (current.get(i).getId().equals(updated.getId())) {
                current.set(i, updated);
                break;
            }
        }
        _expenses.setValue(current);
        calculateTotal();
        
        Expense selected = _selectedExpense.getValue();
        if (selected != null && selected.getId().equals(updated.getId())) {
            _selectedExpense.setValue(updated);
        }
    }

    public void deleteExpense(Expense expense) {
        List<Expense> current = new ArrayList<>(_expenses.getValue());
        current.removeIf(e -> e.getId().equals(expense.getId()));
        _expenses.setValue(current);
        calculateTotal();
        
        Expense selected = _selectedExpense.getValue();
        if (selected != null && selected.getId().equals(expense.getId())) {
            selectExpense(null);
        }
    }

    private void calculateTotal() {
        double total = 0;
        List<Expense> list = _expenses.getValue();
        if (list != null) {
            for (Expense e : list) {
                total += e.getAmount();
            }
        }
        _totalAmount.setValue(total);
    }
}
