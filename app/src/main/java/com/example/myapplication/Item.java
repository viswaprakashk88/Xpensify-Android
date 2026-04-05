package com.example.myapplication;

public class Item {
    private long id;
    private String bankName, receiver, location, creditOrDebit, category;
    private int amount;

    public Item(long id, String bankName, String receiver, String location, int amount, String creditOrDebit) {
        this.id = id;
        this.bankName = bankName;
        this.receiver = receiver;
        this.location = location;
        this.amount = amount;
        this.creditOrDebit = creditOrDebit;

    }

    public long getId() { return id; }
    public String getBankName() { return bankName; }
    public String getReceiver() { return receiver; }
    public String getLocation(){return location;}
    public int getAmount() { return amount; }
    public String getCreditOrDebit() {return creditOrDebit;}
}
