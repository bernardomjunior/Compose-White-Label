package com.bernardo.whitelabel.sample.dnd.reference

import com.bernardo.whitelabel.sample.dnd.reference.data.ReferenceRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceRepository
import com.bernardo.whitelabel.sample.dnd.reference.domain.usecase.GetReferenceDocumentUseCase
import com.bernardo.whitelabel.sample.dnd.reference.domain.usecase.GetReferenceEntriesUseCase
import com.bernardo.whitelabel.sample.dnd.reference.presentation.detail.ReferenceDetailViewModel
import com.bernardo.whitelabel.sample.dnd.reference.presentation.list.ReferenceViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings of the reference feature. Included by `dndModule`. */
internal val referenceModule = module {
    single<ReferenceRepository> { ReferenceRepositoryImpl(get()) }
    factoryOf(::GetReferenceEntriesUseCase)
    factoryOf(::GetReferenceDocumentUseCase)
    viewModelOf(::ReferenceViewModel)
    viewModel { (kind: ReferenceKind, index: String) ->
        ReferenceDetailViewModel(kind = kind, index = index, getReferenceDocument = get())
    }
}
