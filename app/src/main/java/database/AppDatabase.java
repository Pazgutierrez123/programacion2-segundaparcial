package com.uninorte.segparcial.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.uninorte.segparcial.data.dao.LogDao;
import com.uninorte.segparcial.data.entity.LogApp;

@Database(entities = {LogApp.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract LogDao logDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "cliente_uploader_db"   // nombre interno de la BD
                    )
                    .allowMainThreadQueries()   // Solo para este proyecto educativo
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}
