package ktacademy.project.petstore.data.repository

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import ktacademy.project.petstore.data.api.PetApi
import ktacademy.project.petstore.data.model.ApiResponse
import ktacademy.project.petstore.domain.model.Category
import ktacademy.project.petstore.domain.model.Pet
import ktacademy.project.petstore.domain.model.Tag
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

@ExperimentalCoroutinesApi
class PetRepositoryImplTest {

    private lateinit var petApi: PetApi
    private lateinit var repository: PetRepositoryImpl

    @BeforeEach
    fun setUp() {
        petApi = mockk()
        repository = PetRepositoryImpl(petApi)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    private val testPet = Pet(
        id = 1,
        name = "Doggie",
        status = "available",
        category = Category(1, "Dogs"),
        photoUrls = listOf("url"),
        tags = listOf(Tag(1, "dog"))
    )

    @Test
    fun `getPet returns Success on 200 response with body`() = runTest {
        coEvery { petApi.getPet(any()) } returns Response.success(testPet)

        val result = repository.getPet(1).first()

        assertThat(result).isInstanceOf(ApiResponse.Success::class.java)
        assertThat((result as ApiResponse.Success).data).isEqualTo(testPet)
    }

    @Test
    fun `getPet returns Error on 200 response with null body`() = runTest {
        coEvery { petApi.getPet(any()) } returns Response.success(null)

        val result = repository.getPet(1).first()

        assertThat(result).isInstanceOf(ApiResponse.Error::class.java)
        assertThat((result as ApiResponse.Error).message).isEqualTo("Response body is null")
    }

    @Test
    fun `getPet returns Error on 400 response`() = runTest {
        coEvery { petApi.getPet(any()) } returns Response.error(400, "".toResponseBody())

        val result = repository.getPet(1).first()

        assertThat(result).isInstanceOf(ApiResponse.Error::class.java)
        assertThat((result as ApiResponse.Error).code).isEqualTo(400)
        assertThat(result.message).isEqualTo("Invalid ID supplied")
    }

    @Test
    fun `getPet returns Error on 404 response`() = runTest {
        coEvery { petApi.getPet(any()) } returns Response.error(404, "".toResponseBody())

        val result = repository.getPet(1).first()

        assertThat(result).isInstanceOf(ApiResponse.Error::class.java)
        assertThat((result as ApiResponse.Error).code).isEqualTo(404)
        assertThat(result.message).isEqualTo("Pet not found")
    }

    @Test
    fun `getPet returns Error on exception`() = runTest {
        val exceptionMessage = "Network error"
        coEvery { petApi.getPet(any()) } throws IOException(exceptionMessage)

        val result = repository.getPet(1).first()

        assertThat(result).isInstanceOf(ApiResponse.Error::class.java)
        assertThat((result as ApiResponse.Error).message).isEqualTo(exceptionMessage)
    }

    @Test
    fun `getPet rethrows CancellationException`() = runTest {
        coEvery { petApi.getPet(any()) } throws CancellationException()

        assertThrows<CancellationException> {
            repository.getPet(1).first()
        }
    }

    @Test
    fun `addPet returns Success on 200 response with body`() = runTest {
        coEvery { petApi.addPet(any()) } returns Response.success(testPet)

        val result = repository.addPet(testPet).first()

        assertThat(result).isInstanceOf(ApiResponse.Success::class.java)
        assertThat((result as ApiResponse.Success).data).isEqualTo(testPet)
    }

    @Test
    fun `addPet returns Error on 200 response with null body`() = runTest {
        coEvery { petApi.addPet(any()) } returns Response.success(null)

        val result = repository.addPet(testPet).first()

        assertThat(result).isInstanceOf(ApiResponse.Error::class.java)
        assertThat((result as ApiResponse.Error).message).isEqualTo("Response body is null")
    }

    @Test
    fun `addPet returns Error on 405 response`() = runTest {
        coEvery { petApi.addPet(any()) } returns Response.error(405, "".toResponseBody())

        val result = repository.addPet(testPet).first()

        assertThat(result).isInstanceOf(ApiResponse.Error::class.java)
        assertThat((result as ApiResponse.Error).code).isEqualTo(405)
        assertThat(result.message).isEqualTo("Invalid input")
    }

    @Test
    fun `addPet returns Error on exception`() = runTest {
        val exceptionMessage = "Network error"
        coEvery { petApi.addPet(any()) } throws IOException(exceptionMessage)

        val result = repository.addPet(testPet).first()

        assertThat(result).isInstanceOf(ApiResponse.Error::class.java)
        assertThat((result as ApiResponse.Error).message).isEqualTo(exceptionMessage)
    }

    @Test
    fun `addPet rethrows CancellationException`() = runTest {
        coEvery { petApi.addPet(any()) } throws CancellationException()

        assertThrows<CancellationException> {
            repository.addPet(testPet).first()
        }
    }

    @Test
    fun `deletePet returns Success on 200 response`() = runTest {
        coEvery { petApi.deletePet(any(), any()) } returns Response.success("Pet deleted".toResponseBody())

        val result = repository.deletePet(1).first()

        assertThat(result).isInstanceOf(ApiResponse.Success::class.java)
        assertThat((result as ApiResponse.Success).data).isEqualTo("Pet deleted")
    }

    @Test
    fun `deletePet returns Error on 400 response`() = runTest {
        coEvery { petApi.deletePet(any(), any()) } returns Response.error(400, "".toResponseBody())

        val result = repository.deletePet(1).first()

        assertThat(result).isInstanceOf(ApiResponse.Error::class.java)
        assertThat((result as ApiResponse.Error).code).isEqualTo(400)
        assertThat(result.message).isEqualTo("Invalid ID supplied")
    }

    @Test
    fun `deletePet returns Error on 404 response`() = runTest {
        coEvery { petApi.deletePet(any(), any()) } returns Response.error(404, "".toResponseBody())

        val result = repository.deletePet(1).first()

        assertThat(result).isInstanceOf(ApiResponse.Error::class.java)
        assertThat((result as ApiResponse.Error).code).isEqualTo(404)
        assertThat(result.message).isEqualTo("Pet not found")
    }

    @Test
    fun `deletePet returns Error on exception`() = runTest {
        val exceptionMessage = "Network error"
        coEvery { petApi.deletePet(any(), any()) } throws IOException(exceptionMessage)

        val result = repository.deletePet(1).first()

        assertThat(result).isInstanceOf(ApiResponse.Error::class.java)
        assertThat((result as ApiResponse.Error).message).isEqualTo(exceptionMessage)
    }

    @Test
    fun `deletePet rethrows CancellationException`() = runTest {
        coEvery { petApi.deletePet(any(), any()) } throws CancellationException()

        assertThrows<CancellationException> {
            repository.deletePet(1).first()
        }
    }
}