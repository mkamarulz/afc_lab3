package com.example.data

import com.example.domain.IssuedToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TokenRepository(private val tokenDao: TokenDao) {
  val issuedTokens: Flow<List<IssuedToken>> =
    tokenDao.observeAllTokens().map { list -> list.map(TokenEntity::toDomain) }

  suspend fun saveToken(token: IssuedToken) {
    tokenDao.insertToken(TokenEntity.fromDomain(token))
  }

  suspend fun clearAll() {
    tokenDao.clearAll()
  }
}
