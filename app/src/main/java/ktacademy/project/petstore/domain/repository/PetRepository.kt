package ktacademy.project.petstore.domain.repository

import kotlinx.coroutines.flow.Flow
import ktacademy.project.petstore.data.model.ApiResponse
import ktacademy.project.petstore.domain.model.Pet

interface PetRepository {
    fun getPet(id: Int): Flow<ApiResponse<Pet>>

    fun addPet(pet: Pet): Flow<ApiResponse<Pet>>

    fun deletePet(id: Int): Flow<ApiResponse<String>>
}