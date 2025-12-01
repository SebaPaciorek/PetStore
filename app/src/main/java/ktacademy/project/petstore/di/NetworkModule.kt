package ktacademy.project.petstore.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import ktacademy.project.petstore.data.api.PetApi
import ktacademy.project.petstore.network.EnvironmentProvider
import ktacademy.project.petstore.network.PetstoreRequestInterceptor
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import timber.log.Timber
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val MEDIA_TYPE_JSON = "application/json; charset=UTF8"
    private const val DEFAULT_TIMEOUT_SECONDS = 20L
    private const val TAG = "PetStore"

    @Provides
    @Singleton
    fun providePetApi(
        retrofit: Retrofit,
    ): PetApi = retrofit.create(PetApi::class.java)

    @Provides
    @Singleton
    fun provideOkhttp(): Call.Factory =
        OkHttpClient.Builder()
            .connectTimeout(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(DEFAULT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(PetstoreRequestInterceptor()).apply {
                addInterceptor(
                    HttpLoggingInterceptor(logger = { Timber.tag(TAG).d(it) }).apply {
                        level = HttpLoggingInterceptor.Level.BODY
                    },
                )
            }.build()

    @Provides
    @Singleton
    fun provideRetrofit(
        environmentProvider: EnvironmentProvider,
        okHttpClient: dagger.Lazy<Call.Factory>,
    ): Retrofit = Retrofit.Builder()
        .baseUrl(environmentProvider.getBaseUrl())
        .callFactory { okHttpClient.get().newCall(it) }
        .addConverterFactory(Json.asConverterFactory(MEDIA_TYPE_JSON.toMediaType()))
        .build()
}