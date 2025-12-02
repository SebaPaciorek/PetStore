package ktacademy.project.petstore.main

import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ktacademy.project.petstore.data.model.ApiResponse
import ktacademy.project.petstore.domain.model.Category
import ktacademy.project.petstore.domain.model.Pet
import ktacademy.project.petstore.domain.model.Tag
import ktacademy.project.petstore.domain.repository.PetRepository
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    private lateinit var viewModel: MainViewModel

    private val testDispatcher = StandardTestDispatcher()

    private val petRepository: PetRepository = mockk()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = MainViewModel(
            petRepository = petRepository,
        )
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `initial state is correct`() = runTest {
        val initialState = Main.PetUiState()
        assertThat(viewModel.uiState.value).isEqualTo(initialState)
    }

    @Test
    fun `onUserEvent OnPetNameChanged updates petName`() = runTest {
        val newName = "Doggie"
        val uiStateBefore = viewModel.uiState.value
        viewModel.onUserEvent(Main.UserEvent.OnPetNameChanged(newName))
        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                petName = newName
            )
        )
    }

    @Test
    fun `onUserEvent OnPetStatusChanged updates petStatus`() = runTest {
        val newStatus = "available"
        val uiStateBefore = viewModel.uiState.value
        viewModel.onUserEvent(Main.UserEvent.OnPetStatusChanged(newStatus))
        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                petStatus = newStatus
            )
        )
    }

    @Test
    fun `onUserEvent OnGetPetIdChanged updates getPetId`() = runTest {
        val newId = "123"
        val uiStateBefore = viewModel.uiState.value
        viewModel.onUserEvent(Main.UserEvent.OnGetPetIdChanged(newId))
        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                getPetId = newId
            )
        )
    }

    @Test
    fun `onUserEvent OnDeletePetIdChanged updates deletePetId`() = runTest {
        val newId = "123"
        val uiStateBefore = viewModel.uiState.value
        viewModel.onUserEvent(Main.UserEvent.OnDeletePetIdChanged(newId))
        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                deletePetId = newId
            )
        )
    }

    @Test
    fun `onAddPetClicked updates state on success`() = runTest(testDispatcher) {
        val petName = "Doggie"
        val petStatus = "available"
        viewModel.onUserEvent(Main.UserEvent.OnPetNameChanged(petName))
        viewModel.onUserEvent(Main.UserEvent.OnPetStatusChanged(petStatus))

        val pet = Pet(
            id = 1,
            name = petName,
            status = petStatus,
            category = Category(1, "Main Category"),
            photoUrls = listOf("https://example.com/photo.jpg"),
            tags = listOf(Tag(1, "tag1"))
        )
        val successResponse = ApiResponse.Success(pet)

        every { petRepository.addPet(any()) } returns flowOf(successResponse)

        val uiStateBefore = viewModel.uiState.value

        viewModel.onUserEvent(Main.UserEvent.AddPetClicked)

        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                addPetResult = successResponse,
                isAddingPet = false
            )
        )
    }

    @Test
    fun `onAddPetClicked updates state on start and onEach`() = runTest(testDispatcher) {
        val petName = "Doggie"
        val petStatus = "available"
        viewModel.onUserEvent(Main.UserEvent.OnPetNameChanged(petName))
        viewModel.onUserEvent(Main.UserEvent.OnPetStatusChanged(petStatus))

        val pet = Pet(
            id = 1,
            name = petName,
            status = petStatus,
            category = Category(1, "Main Category"),
            photoUrls = listOf("https://example.com/photo.jpg"),
            tags = listOf(Tag(1, "tag1"))
        )
        val successResponse = ApiResponse.Success(pet)

        val flow = MutableSharedFlow<ApiResponse<Pet>>()
        every { petRepository.addPet(any()) } returns flow

        var uiStateBefore = viewModel.uiState.value

        viewModel.onUserEvent(Main.UserEvent.AddPetClicked)

        runCurrent()
        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                isAddingPet = true,
                addPetResult = null,
                errorMessage = null
            )
        )

        uiStateBefore = viewModel.uiState.value

        flow.emit(successResponse)

        runCurrent()
        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                addPetResult = successResponse,
            )
        )
    }

    @Test
    fun `onAddPetClicked updates state on error`() = runTest(testDispatcher) {
        val errorMessage = "Network error"
        every { petRepository.addPet(any()) } returns flow {
            throw RuntimeException(
                errorMessage
            )
        }

        val uiStateBefore = viewModel.uiState.value

        viewModel.onUserEvent(Main.UserEvent.AddPetClicked)

        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                errorMessage = errorMessage,
                isAddingPet = false
            )
        )
    }

    @Test
    fun `onDeletePetClicked updates state on success`() = runTest(testDispatcher) {
        val deleteId = "1"
        viewModel.onUserEvent(Main.UserEvent.OnDeletePetIdChanged(deleteId))

        val successResponse = ApiResponse.Success("Pet deleted")
        every { petRepository.deletePet(deleteId.toInt()) } returns flowOf(successResponse)

        val uiStateBefore = viewModel.uiState.value
        viewModel.onUserEvent(Main.UserEvent.DeletePetClicked)

        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                deletePetResult = successResponse,
                isDeletingPet = false
            )
        )
    }

    @Test
    fun `onDeletePetClicked updates state on start and onEach`() = runTest(testDispatcher) {
        val deleteId = "1"
        viewModel.onUserEvent(Main.UserEvent.OnDeletePetIdChanged(deleteId))

        val successResponse = ApiResponse.Success("Pet deleted")
        val flow = MutableSharedFlow<ApiResponse<String>>()
        every { petRepository.deletePet(deleteId.toInt()) } returns flow

        var uiStateBefore = viewModel.uiState.value
        viewModel.onUserEvent(Main.UserEvent.DeletePetClicked)

        runCurrent()
        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                isDeletingPet = true,
                deletePetResult = null,
                errorMessage = null
            )
        )

        uiStateBefore = viewModel.uiState.value
        flow.emit(successResponse)

        runCurrent()
        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                deletePetResult = successResponse
            )
        )
    }

    @Test
    fun `onDeletePetClicked updates state on error`() = runTest(testDispatcher) {
        val deleteId = "1"
        viewModel.onUserEvent(Main.UserEvent.OnDeletePetIdChanged(deleteId))

        val errorMessage = "Network error"
        every { petRepository.deletePet(deleteId.toInt()) } returns flow { throw RuntimeException(errorMessage) }

        val uiStateBefore = viewModel.uiState.value
        viewModel.onUserEvent(Main.UserEvent.DeletePetClicked)

        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                errorMessage = errorMessage,
                isDeletingPet = false
            )
        )
    }

    @Test
    fun `onGetPetClicked updates state on success`() = runTest(testDispatcher) {
        val getId = "1"
        viewModel.onUserEvent(Main.UserEvent.OnGetPetIdChanged(getId))

        val pet = Pet(
            id = 1,
            name = "Doggie",
            status = "available",
            category = Category(1, "Main Category"),
            photoUrls = listOf("https://example.com/photo.jpg"),
            tags = listOf(Tag(1, "tag1"))
        )
        val successResponse = ApiResponse.Success(pet)
        every { petRepository.getPet(getId.toInt()) } returns flowOf(successResponse)

        val uiStateBefore = viewModel.uiState.value
        viewModel.onUserEvent(Main.UserEvent.GetPetClicked)

        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                getPetResult = successResponse,
                isGettingPet = false
            )
        )
    }

    @Test
    fun `onGetPetClicked updates state on start and onEach`() = runTest(testDispatcher) {
        val getId = "1"
        viewModel.onUserEvent(Main.UserEvent.OnGetPetIdChanged(getId))

        val pet = Pet(
            id = 1,
            name = "Doggie",
            status = "available",
            category = Category(1, "Main Category"),
            photoUrls = listOf("https://example.com/photo.jpg"),
            tags = listOf(Tag(1, "tag1"))
        )
        val successResponse = ApiResponse.Success(pet)
        val flow = MutableSharedFlow<ApiResponse<Pet>>()
        every { petRepository.getPet(getId.toInt()) } returns flow

        var uiStateBefore = viewModel.uiState.value
        viewModel.onUserEvent(Main.UserEvent.GetPetClicked)

        runCurrent()
        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                isGettingPet = true,
                getPetResult = null,
                errorMessage = null
            )
        )

        uiStateBefore = viewModel.uiState.value
        flow.emit(successResponse)

        runCurrent()
        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                getPetResult = successResponse
            )
        )
    }

    @Test
    fun `onGetPetClicked updates state on error`() = runTest(testDispatcher) {
        val getId = "1"
        viewModel.onUserEvent(Main.UserEvent.OnGetPetIdChanged(getId))

        val errorMessage = "Network error"
        every { petRepository.getPet(getId.toInt()) } returns flow { throw RuntimeException(errorMessage) }

        val uiStateBefore = viewModel.uiState.value
        viewModel.onUserEvent(Main.UserEvent.GetPetClicked)

        advanceUntilIdle()

        assertThat(viewModel.uiState.value).isEqualTo(
            uiStateBefore.copy(
                errorMessage = errorMessage,
                isGettingPet = false
            )
        )
    }
}