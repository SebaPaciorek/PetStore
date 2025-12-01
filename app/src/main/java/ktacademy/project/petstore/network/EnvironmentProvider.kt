package ktacademy.project.petstore.network

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EnvironmentProvider @Inject constructor() {
    private var currentEnvironment: Environment = Environment.DEVELOPMENT

    fun getBaseUrl(): String = currentEnvironment.baseUrl

    fun setEnvironment(environment: Environment) {
        currentEnvironment = environment
    }
}