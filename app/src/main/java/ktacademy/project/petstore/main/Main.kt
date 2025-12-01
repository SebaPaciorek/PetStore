package ktacademy.project.petstore.main

import ktacademy.project.petstore.data.model.ApiResponse
import ktacademy.project.petstore.domain.model.Pet

object Main {
    sealed interface UserEvent {
        data class OnPetNameChanged(val name: String) : UserEvent
        data class OnPetStatusChanged(val status: String) : UserEvent
        data class OnGetPetIdChanged(val id: String) : UserEvent
        data class OnDeletePetIdChanged(val id: String) : UserEvent
        data object AddPetClicked : UserEvent
        data object GetPetClicked : UserEvent
        data object DeletePetClicked : UserEvent
    }

    data class PetUiState(
        // Add Pet State
        val petName: String = "",
        val petStatus: String = "",
        val addPetResult: ApiResponse<Pet>? = null,
        val isAddingPet: Boolean = false,

        // Get/Delete Pet State
        val getPetId: String = "",
        val deletePetId: String = "",
        val getPetResult: ApiResponse<Pet>? = null,
        val isGettingPet: Boolean = false,
        val deletePetResult: ApiResponse<String>? = null,
        val isDeletingPet: Boolean = false,

        val errorMessage: String? = null
    )
}