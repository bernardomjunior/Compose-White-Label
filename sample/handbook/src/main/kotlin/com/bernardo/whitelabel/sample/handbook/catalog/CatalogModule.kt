package com.bernardo.whitelabel.sample.handbook.catalog

import com.bernardo.whitelabel.sample.handbook.catalog.data.CurriculumRepositoryImpl
import com.bernardo.whitelabel.sample.handbook.catalog.domain.CurriculumRepository
import com.bernardo.whitelabel.sample.handbook.catalog.domain.usecase.GetCatalogUseCase
import com.bernardo.whitelabel.sample.handbook.catalog.domain.usecase.GetLessonUseCase
import com.bernardo.whitelabel.sample.handbook.catalog.presentation.detail.LessonDetailViewModel
import com.bernardo.whitelabel.sample.handbook.catalog.presentation.list.CatalogViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings of the curriculum catalog & lesson reader feature. */
internal val catalogModule = module {
    single<CurriculumRepository> {
        CurriculumRepositoryImpl(api = get(), bundled = get())
    }
    factoryOf(::GetCatalogUseCase)
    factoryOf(::GetLessonUseCase)
    viewModelOf(::CatalogViewModel)
    viewModel { (lessonId: String) ->
        LessonDetailViewModel(lessonId = lessonId, getLesson = get())
    }
}
