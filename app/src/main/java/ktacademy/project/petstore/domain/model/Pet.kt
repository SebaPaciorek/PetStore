package ktacademy.project.petstore.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Pet(
    val id: Int,
    val name: String,
    val category: Category? = null,
    val photoUrls: List<String>,
    val tags: List<Tag>? = null,
    val status: String
)