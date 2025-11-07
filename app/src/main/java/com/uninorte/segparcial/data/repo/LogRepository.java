package com.uninorte.segparcial.data.repo;

import android.content.Context;

import com.uninorte.segparcial.data.database.AppDatabase;
import com.uninorte.segparcial.data.entity.LogApp;

import java.util.List;

public class LogRepository {

    private final AppDatabase db;

    public LogRepository(Context context) {
        db = AppDatabase.getInstance(context);
    }

    // ✅ Guarda un log en la base de datos
    public void insertLog(String descripcionError, String claseOrigen) {

        String fechaHora = String.valueOf(System.currentTimeMillis());

        LogApp log = new LogApp(
                fechaHora,
                descripcionError,
                claseOrigen
        );

        db.logDao().insert(log);
    }

    // ✅ Método que usas desde ClientFormActivity para registrar errores automáticamente
    public void logError(String descripcionError, String claseOrigen) {
        insertLog(descripcionError, claseOrigen);
    }

    // ✅ Obtener todos los logs (para WorkManager)
    public List<LogApp> getAllLogs() {
        return db.logDao().getAll();
    }

    // ✅ Borrar todos los logs luego de sincronizar
    public void clearLogs() {
        db.logDao().deleteAll();
    }
}
