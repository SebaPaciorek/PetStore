package ktacademy.project.petstore.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ktacademy.project.petstore.data.api.PetApi
import ktacademy.project.petstore.data.repository.PetRepositoryImpl
import ktacademy.project.petstore.domain.repository.PetRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun providePetRepository(petApi: PetApi): PetRepository = PetRepositoryImpl(petApi)
}