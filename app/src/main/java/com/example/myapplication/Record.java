package com.example.myapplication;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "records")
public class Record {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String bankName,timeDate,receiver, creditOrDebit, latitude, longitude, category;
    public int amount;

    public Record(String bankName, String receiver, String timeDate, int amount, String creditOrDebit, String latitude, String longitude, String category) {
        this.bankName = bankName;
        this.timeDate = timeDate;
        this.amount = amount;
        this.creditOrDebit = creditOrDebit;
        this.receiver = receiver;
        this.latitude = latitude;
        this.longitude = longitude;
        this.category = category;
    }

    public String getBankName() {
        return this.bankName;
    }
    public String getReceiver() {
        return this.receiver;
    }
    public String getLatitude() {
        return this.latitude;
    }
    public String getLongitude() {
        return this.longitude;
    }
    public String getCreditOrDebit() {
        return this.creditOrDebit;
    }
    public int getAmount() {
        return amount;
    }

    public String getTimeDate() {
        return this.timeDate;
    }

    public int getId() {return this.id;}

    public String getCategory () {
        return this.category;
    }


}
