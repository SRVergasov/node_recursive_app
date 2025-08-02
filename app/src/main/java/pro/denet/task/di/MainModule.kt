package pro.denet.task.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import pro.denet.task.data.NodeRepositoryImpl
import pro.denet.task.domain.repository.NodeRepository

@Module
@InstallIn(ViewModelComponent::class)
interface MainModule {

    @Binds
    @ViewModelScoped
    fun repository(nodeRepositoryImpl: NodeRepositoryImpl): NodeRepository
}