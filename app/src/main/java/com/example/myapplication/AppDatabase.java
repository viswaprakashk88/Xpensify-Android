package com.example.myapplication;

import androidx.room.Database;
import androidx.room.RoomDatabase;
@Database(entities = {Record.class}, version = 8)
public abstract class AppDatabase extends RoomDatabase{
    public abstract RecordDao recordDao();
}
