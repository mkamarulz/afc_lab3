package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TokenDao {
  @Query("SELECT * FROM issued_tokens ORDER BY issuedAtMillis DESC")
  fun observeAllTokens(): Flow<List<TokenEntity>>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertToken(token: TokenEntity)

  @Query("DELETE FROM issued_tokens")
  suspend fun clearAll()
}
