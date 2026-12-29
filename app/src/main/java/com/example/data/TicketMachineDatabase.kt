package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [TokenEntity::class], version = 1, exportSchema = false)
abstract class TicketMachineDatabase : RoomDatabase() {
  abstract fun tokenDao(): TokenDao

  companion object {
    @Volatile
    private var INSTANCE: TicketMachineDatabase? = null

    fun getInstance(context: Context): TicketMachineDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          TicketMachineDatabase::class.java,
          "py_ticket_machine.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
