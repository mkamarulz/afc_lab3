package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.IssuedToken

@Entity(tableName = "issued_tokens")
data class TokenEntity(
  @PrimaryKey val tokenId: String,
  val originCode: String,
  val originName: String,
  val destinationCode: String,
  val destinationName: String,
  val fareSen: Int,
  val insertedSen: Int,
  val changeSen: Int,
  val issuedAtMillis: Long,
) {
  fun toDomain(): IssuedToken = IssuedToken(
    tokenId = tokenId,
    originCode = originCode,
    originName = originName,
    destinationCode = destinationCode,
    destinationName = destinationName,
    fareSen = fareSen,
    insertedSen = insertedSen,
    changeSen = changeSen,
    issuedAtMillis = issuedAtMillis,
  )

  companion object {
    fun fromDomain(token: IssuedToken): TokenEntity = TokenEntity(
      tokenId = token.tokenId,
      originCode = token.originCode,
      originName = token.originName,
      destinationCode = token.destinationCode,
      destinationName = token.destinationName,
      fareSen = token.fareSen,
      insertedSen = token.insertedSen,
      changeSen = token.changeSen,
      issuedAtMillis = token.issuedAtMillis,
    )
  }
}
