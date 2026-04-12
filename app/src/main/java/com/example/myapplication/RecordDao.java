package com.example.myapplication;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;
@Dao
public interface RecordDao {
    @Insert
    void insertRecord(Record record);

    @Query("SELECT * FROM records ORDER BY id DESC")
    LiveData<List<Record>> getAllRecords();

    @Query("SELECT DISTINCT bankName FROM records")
    List<String> getAllBankNames();

    @Query("SELECT * from records WHERE category LIKE '%' || :category || '%' AND timeDate LIKE '%' || :month || '%'")
    List<Record> getLabelTotal(String category, String month);

    @Query("SELECT * FROM records")
    List<Record> getAllRecordsSync();

    @Query("SELECT * FROM records WHERE id > :id")
    List<Record> getCustomRecords(int id);

    @Query("UPDATE records SET category = :category WHERE id = :index")
    void updateCategory(String category, int index);



    @Query("SELECT * FROM records WHERE id = (SELECT MAX(id) FROM records)")
    Record getLastRecord();

    @Query("SELECT DISTINCT bankName FROM records ")
    List<String> getDistinctBankNames();


    @Query("SELECT * FROM records WHERE bankName = 'HDFC Bank' ORDER BY id DESC")
    List<Record> getHDFCRecords();

    @Query("SELECT * FROM records WHERE bankName = 'AXIS Bank' ORDER BY id DESC")
    List<Record> getAXISRecords();

    @Query("SELECT * FROM records ORDER BY id DESC")
    List<Record> getAllRecords2();


    @Query("SELECT SUM(amount) FROM records WHERE timeDate LIKE '%' || :monthName || '%'")
    int getRecordsBasedOnMonth(String monthName);


    @Query("SELECT * FROM records WHERE id = :id")
    Record getRecord(int id);
}


