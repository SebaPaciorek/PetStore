package ktacademy.project.petstore.data.repository

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import ktacademy.project.petstore.data.api.PetApi
import ktacademy.project.petstore.data.model.ApiResponse
import ktacademy.project.petstore.domain.model.Pet
import ktacademy.project.petstore.domain.repository.PetRepository
import javax.inject.Inject

class PetRepositoryImpl @Inject constructor(
    private val petApi: PetApi,
) : PetRepository {
    override fun getPet(id: Int): Flow<ApiResponse<Pet>> = flow {
        try {
            val response = petApi.getPet(id = id)
            when (response.code()) {
                200 -> {
                    val pet: Pet? = response.body()
                    if (pet != null) {
                        emit(ApiResponse.Success(data = pet))
                    } else {
                        emit(ApiResponse.Error(code = -1, message = "Response body is null"))
                    }
                }

                400 -> emit(ApiResponse.Error(code = 400, message = "Invalid ID supplied"))
                404 -> emit(ApiResponse.Error(code = 404, message = "Pet not found"))
                else -> emit(
                    ApiResponse.Error(
                        code = response.code(),
                        message = response.message().ifEmpty { "An unexpected error occurred" }
                    )
                )
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            emit(
                ApiResponse.Error(
                    code = -1,
                    message = e.message ?: "Unknown Error"
                )
            )
        }
    }

    override fun addPet(pet: Pet): Flow<ApiResponse<Pet>> = flow {
        try {
            val response = petApi.addPet(pet = pet)
            when (response.code()) {
                200 -> {
                    val addedPet: Pet? = response.body()
                    if (addedPet != null) {
                        emit(ApiResponse.Success(data = addedPet))
                    } else {
                        emit(ApiResponse.Error(code = -1, message = "Response body is null"))
                    }
                }

                405 -> emit(ApiResponse.Error(code = 405, message = "Invalid input"))
                else -> emit(
                    ApiResponse.Error(
                        code = response.code(),
                        message = response.message().ifEmpty { "An unexpected error occurred" }
                    )
                )
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            emit(
                ApiResponse.Error(
                    code = -1,
                    message = e.message ?: "Unknown Error"
                )
            )
        }
    }

    override fun deletePet(id: Int): Flow<ApiResponse<String>> = flow {
        try {
            val response = petApi.deletePet(apiKey = API_KEY, id = id)
            when (response.code()) {
                200 -> emit(ApiResponse.Success(response.body()?.string() ?: "Pet deleted successfully"))
                400 -> emit(ApiResponse.Error(code = 400, message = "Invalid ID supplied"))
                404 -> emit(ApiResponse.Error(code = 404, message = "Pet not found"))
                else -> emit(
                    ApiResponse.Error(
                        code = response.code(),
                        message = response.message().ifEmpty { "An unexpected error occurred" }
                    )
                )
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            emit(
                ApiResponse.Error(
                    code = -1,
                    message = e.message ?: "Unknown Error"
                )
            )
        }
    }

    private companion object {
        const val API_KEY = "special-key"
    }
}