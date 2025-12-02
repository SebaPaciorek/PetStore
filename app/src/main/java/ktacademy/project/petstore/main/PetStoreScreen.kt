package ktacademy.project.petstore.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ktacademy.project.petstore.R
import ktacademy.project.petstore.data.model.ApiResponse

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetStoreScreen(
    uiState: Main.PetUiState,
    onUserEvent: (Main.UserEvent) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(id = R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "add_pet_section") {
                AddPetSection(
                    uiState = uiState,
                    onUserEvent = onUserEvent
                )
            }
            item(key = "get_pet_section") {
                GetPetSection(
                    uiState = uiState,
                    onUserEvent = onUserEvent
                )
            }
            item(key = "delete_pet_section") {
                DeletePetSection(
                    uiState = uiState,
                    onUserEvent = onUserEvent
                )
            }
        }
    }
}

@Composable
private fun AddPetSection(
    uiState: Main.PetUiState,
    onUserEvent: (Main.UserEvent) -> Unit
) {
    EndpointCard(
        title = stringResource(id = R.string.post_pet_title),
        description = stringResource(id = R.string.post_pet_description)
    ) {
        OutlinedTextField(
            value = uiState.petName,
            onValueChange = { onUserEvent(Main.UserEvent.OnPetNameChanged(it)) },
            label = { Text(stringResource(id = R.string.pet_name_label)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = uiState.petStatus,
            onValueChange = { onUserEvent(Main.UserEvent.OnPetStatusChanged(it)) },
            label = { Text(stringResource(id = R.string.pet_status_label)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { onUserEvent(Main.UserEvent.AddPetClicked) },
            enabled = !uiState.isAddingPet && uiState.petName.isNotBlank() && uiState.petStatus.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (uiState.isAddingPet) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(id = R.string.adding_pet_button))
            } else {
                Text(stringResource(id = R.string.add_pet_button))
            }
        }
        uiState.addPetResult?.let { result ->
            Spacer(Modifier.height(8.dp))
            ResponseView(response = result)
        }
    }
}

@Composable
private fun GetPetSection(
    uiState: Main.PetUiState,
    onUserEvent: (Main.UserEvent) -> Unit
) {
    EndpointCard(
        title = stringResource(id = R.string.get_pet_title),
        description = stringResource(id = R.string.get_pet_description)
    ) {
        OutlinedTextField(
            value = uiState.getPetId,
            onValueChange = { onUserEvent(Main.UserEvent.OnGetPetIdChanged(it)) },
            label = { Text(stringResource(id = R.string.pet_id_label)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { onUserEvent(Main.UserEvent.GetPetClicked) },
            enabled = !uiState.isGettingPet && uiState.getPetId.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (uiState.isGettingPet) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(id = R.string.getting_pet_button))
            } else {
                Text(stringResource(id = R.string.get_pet_button))
            }
        }
        uiState.getPetResult?.let { result ->
            Spacer(Modifier.height(8.dp))
            ResponseView(response = result)
        }
    }
}

@Composable
private fun DeletePetSection(
    uiState: Main.PetUiState,
    onUserEvent: (Main.UserEvent) -> Unit
) {
    EndpointCard(
        title = stringResource(id = R.string.delete_pet_title),
        description = stringResource(id = R.string.delete_pet_description)
    ) {
        OutlinedTextField(
            value = uiState.deletePetId,
            onValueChange = { onUserEvent(Main.UserEvent.OnDeletePetIdChanged(it)) },
            label = { Text(stringResource(id = R.string.pet_id_label)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { onUserEvent(Main.UserEvent.DeletePetClicked) },
            enabled = !uiState.isDeletingPet && uiState.deletePetId.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (uiState.isDeletingPet) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(id = R.string.deleting_pet_button))
            } else {
                Text(stringResource(id = R.string.delete_pet_button))
            }
        }
        uiState.deletePetResult?.let { result ->
            Spacer(Modifier.height(8.dp))
            ResponseView(response = result)
        }
    }
}

@Composable
private fun EndpointCard(
    title: String,
    description: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(text = description, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun <T> ResponseView(response: ApiResponse<T>) {
    val (backgroundColor, textColor) = when (response) {
        is ApiResponse.Success -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        is ApiResponse.Error -> Color(0xFFFFEBEE) to Color(0xFFC62828)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor, RoundedCornerShape(4.dp))
            .border(1.dp, textColor, RoundedCornerShape(4.dp))
            .padding(8.dp)
    ) {
        Text(
            stringResource(id = R.string.response_title),
            fontWeight = FontWeight.Bold,
            color = textColor
        )
        Spacer(Modifier.height(4.dp))
        val responseText = when (response) {
            is ApiResponse.Success -> stringResource(
                id = R.string.response_success,
                response.data.toString()
            )

            is ApiResponse.Error -> response.message?.let { stringResource(id = R.string.response_error, it) }
        }
        Text(text = responseText ?: "", color = textColor, fontSize = 14.sp)
    }
}