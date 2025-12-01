package ktacademy.project.petstore.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Tag(
    val id: Long? = null,
    val name: String? = null
)
