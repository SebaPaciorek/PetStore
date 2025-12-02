package ktacademy.project.petstore.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import ktacademy.project.petstore.domain.model.Category
import ktacademy.project.petstore.domain.model.Pet
import ktacademy.project.petstore.domain.model.Tag
import ktacademy.project.petstore.domain.repository.PetRepository
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class MainViewModel @Inject constructor(
    private val petRepository: PetRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(Main.PetUiState())
    val uiState = _uiState.asStateFlow()

    fun onUserEvent(event: Main.UserEvent) {
        when (event) {
            Main.UserEvent.AddPetClicked -> onAddPetClicked()
            Main.UserEvent.DeletePetClicked -> onDeletePetClicked()
            Main.UserEvent.GetPetClicked -> onGetPetClicked()
            is Main.UserEvent.OnGetPetIdChanged -> onGetPetIdChanged(id = event.id)
            is Main.UserEvent.OnDeletePetIdChanged -> onDeletePetIdChanged(id = event.id)
            is Main.UserEvent.OnPetNameChanged -> onPetNameChanged(name = event.name)
            is Main.UserEvent.OnPetStatusChanged -> onPetStatusChanged(status = event.status)
        }
    }

    private fun onAddPetClicked() {
        val status = uiState.value.petStatus
        val name = uiState.value.petName

        val pet = Pet(
            id = Random.nextInt(1, Int.MAX_VALUE),
            name = name,
            status = status,
            category = Category(1, "Main Category"),
            photoUrls = listOf("https://example.com/photo.jpg"),
            tags = listOf(Tag(1, "tag1"))
        )

        petRepository.addPet(pet = pet)
            .onEach { result ->
                _uiState.update { it.copy(addPetResult = result) }
            }
            .onStart {
                _uiState.update {
                    it.copy(
                        isAddingPet = true,
                        addPetResult = null,
                        errorMessage = null
                    )
                }
            }.onCompletion {
                _uiState.update { it.copy(isAddingPet = false) }
            }
            .catch { exception ->
                _uiState.update {
                    it.copy(errorMessage = exception.message)
                }
            }
            .launchIn(viewModelScope)
    }

    private fun onDeletePetClicked() {
        val id = uiState.value.deletePetId.toIntOrNull() ?: return

        petRepository.deletePet(id)
            .onEach { result ->
                _uiState.update { it.copy(deletePetResult = result) }
            }
            .onStart {
                _uiState.update {
                    it.copy(
                        isDeletingPet = true,
                        deletePetResult = null,
                        errorMessage = null
                    )
                }
            }
            .onCompletion { _uiState.update { it.copy(isDeletingPet = false) } }
            .catch { exception ->
                _uiState.update {
                    it.copy(errorMessage = exception.message)
                }
            }
            .launchIn(viewModelScope)
    }

    private fun onGetPetClicked() {
        val id = uiState.value.getPetId.toIntOrNull() ?: return

        petRepository.getPet(id)
            .onEach { result ->
                _uiState.update { it.copy(getPetResult = result) }
            }
            .onStart {
                _uiState.update {
                    it.copy(
                        isGettingPet = true,
                        getPetResult = null,
                        errorMessage = null
                    )
                }
            }
            .onCompletion { _uiState.update { it.copy(isGettingPet = false) } }
            .catch { exception ->
                _uiState.update {
                    it.copy(errorMessage = exception.message)
                }
            }
            .launchIn(viewModelScope)
    }

    private fun onGetPetIdChanged(id: String) = _uiState.update { it.copy(getPetId = id) }

    private fun onDeletePetIdChanged(id: String) = _uiState.update { it.copy(deletePetId = id) }

    private fun onPetNameChanged(name: String) = _uiState.update { it.copy(petName = name) }

    private fun onPetStatusChanged(status: String) = _uiState.update { it.copy(petStatus = status) }
}