package ktacademy.project.petstore.data.api

import ktacademy.project.petstore.domain.model.Pet
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface PetApi {
    @GET("pet/{petId}")
    suspend fun getPet(@Path("petId") id: Int): Response<Pet>

    @POST("pet")
    suspend fun addPet(@Body pet: Pet): Response<Pet>

    @DELETE("pet/{petId}")
    suspend fun deletePet(@Header("api_key") apiKey: String, @Path("petId") id: Int): Response<ResponseBody>
}