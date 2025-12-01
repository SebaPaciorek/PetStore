package ktacademy.project.petstore.network

enum class Environment(val baseUrl: String) {
    DEVELOPMENT("https://petstore3.swagger.io/api/v3/"),
    PRODUCTION(""),
}