package com.bernardo.whitelabel.sample.dnd.bestiary.domain.usecase

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.usecase.UseCase
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterModel
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

/** Loads the full stat block of one monster by its API index. */
class GetMonsterUseCase(private val repository: MonsterRepository) :
    UseCase<String, DataResult<MonsterModel, DataError>> {
    override suspend fun invoke(params: String): DataResult<MonsterModel, DataError> = repository.monster(params)
}
