package com.test.labexam.data;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.annotation.NonNull;
import java.util.UUID;

public class Expense implements Parcelable {
    private final String id;
    private final double amount;
    private final String category;
    private final String date;
    private final String note;

    public Expense(double amount, String category, String date, String note) {
        this(UUID.randomUUID().toString(), amount, category, date, note);
    }

    public Expense(String id, double amount, String category, String date, String note) {
        this.id = id;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.note = note;
    }

    protected Expense(Parcel in) {
        id = in.readString();
        amount = in.readDouble();
        category = in.readString();
        date = in.readString();
        note = in.readString();
    }

    public static final Creator<Expense> CREATOR = new Creator<Expense>() {
        @Override
        public Expense createFromParcel(Parcel in) {
            return new Expense(in);
        }

        @Override
        public Expense[] newArray(int size) {
            return new Expense[size];
        }
    };

    public String getId() { return id; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getDate() { return date; }
    public String getNote() { return note; }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeDouble(amount);
        dest.writeString(category);
        dest.writeString(date);
        dest.writeString(note);
    }
}
