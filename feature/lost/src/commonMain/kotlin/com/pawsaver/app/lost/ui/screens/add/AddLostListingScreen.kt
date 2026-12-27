package com.pawsaver.app.lost.ui.screens.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.Gender
import com.pawsaver.app.lost.resources.Res
import com.pawsaver.app.lost.resources.lost_add_title
import com.pawsaver.app.lost.resources.lost_field_birth_date
import com.pawsaver.app.lost.resources.lost_field_breed
import com.pawsaver.app.lost.resources.lost_field_description
import com.pawsaver.app.lost.resources.lost_field_gender
import com.pawsaver.app.lost.resources.lost_field_last_seen_date
import com.pawsaver.app.lost.resources.lost_field_location
import com.pawsaver.app.lost.resources.lost_field_name
import com.pawsaver.app.lost.resources.lost_field_type
import com.pawsaver.app.lost.resources.lost_field_weight
import com.pawsaver.app.lost.resources.lost_publish
import com.pawsaver.app.lost.resources.lost_select_location
import com.pawsaver.app.ui.components.AppButton
import com.pawsaver.app.ui.components.AppDatePickerField
import com.pawsaver.app.ui.components.AppDropdownField
import com.pawsaver.app.ui.components.AppOutlinedButton
import com.pawsaver.app.ui.components.AppScaffold
import com.pawsaver.app.ui.components.AppTextInput
import com.pawsaver.app.ui.components.PetImagePicker
import com.pawsaver.app.ui.resources.Res as CoreRes
import com.pawsaver.app.ui.resources.core_not_vaccinated
import com.pawsaver.app.ui.resources.core_vaccinated
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import org.jetbrains.compose.resources.stringResource

private const val DESCRIPTION_MIN_LINES = 3

@Composable
internal fun AddLostListingScreen(
    pickedLatitude: Double?,
    pickedLongitude: Double?,
    viewState: AddLostListingViewModel.ViewState
) {
    val launcher = rememberFilePickerLauncher(
        type = FileKitType.Image,
        mode = FileKitMode.Single
    ) { file ->
        viewState.onAction(AddLostListingViewModel.Action.SelectPhoto(file))
    }

    LaunchedEffect(pickedLatitude, pickedLongitude) {
        if (pickedLatitude != null && pickedLongitude != null) {
            viewState.onAction(AddLostListingViewModel.Action.SetPickedLocation(pickedLatitude, pickedLongitude))
        }
    }

    AppScaffold(
        title = stringResource(Res.string.lost_add_title),
        onNavigateBack = { viewState.onAction(AddLostListingViewModel.Action.NavigateBack) }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding).imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = AppLayout.MaxContentWidth)
                    .verticalScroll(rememberScrollState())
                    .padding(AppSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
            ) {
                PetImagePicker(
                    image = viewState.photo,
                    onAddImage = { launcher.launch() },
                    onRemoveImage = { viewState.onAction(AddLostListingViewModel.Action.SelectPhoto(null)) }
                )
                AppTextInput(
                    value = viewState.name,
                    onValueChange = { viewState.onAction(AddLostListingViewModel.Action.UpdateName(it)) },
                    label = stringResource(Res.string.lost_field_name)
                )
                AppDropdownField(
                    value = viewState.type,
                    onValueChange = { viewState.onAction(AddLostListingViewModel.Action.SelectType(it)) },
                    label = stringResource(Res.string.lost_field_type),
                    items = AnimalType.entries,
                    itemToString = { it.prettyName() }
                )
                AppDropdownField(
                    value = viewState.breed,
                    onValueChange = { viewState.onAction(AddLostListingViewModel.Action.UpdateBreed(it)) },
                    label = stringResource(Res.string.lost_field_breed),
                    items = viewState.breeds.filter { it.contains(viewState.breed, ignoreCase = true) },
                    editable = true,
                    textValue = viewState.breed,
                    onTextChange = { viewState.onAction(AddLostListingViewModel.Action.UpdateBreed(it)) }
                )
                AppDropdownField(
                    value = viewState.gender,
                    onValueChange = { viewState.onAction(AddLostListingViewModel.Action.SelectGender(it)) },
                    label = stringResource(Res.string.lost_field_gender),
                    items = Gender.entries,
                    itemToString = { it.prettyName() }
                )
                AppDatePickerField(
                    value = viewState.birthDate,
                    onDateSelected = { viewState.onAction(AddLostListingViewModel.Action.UpdateBirthDate(it)) },
                    label = stringResource(Res.string.lost_field_birth_date)
                )
                AppDatePickerField(
                    value = viewState.lastSeenDate,
                    onDateSelected = { viewState.onAction(AddLostListingViewModel.Action.UpdateLastSeenDate(it)) },
                    label = stringResource(Res.string.lost_field_last_seen_date)
                )
                AppTextInput(
                    value = viewState.weight,
                    onValueChange = { viewState.onAction(AddLostListingViewModel.Action.UpdateWeight(it)) },
                    label = stringResource(Res.string.lost_field_weight),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                AppTextInput(
                    value = viewState.address,
                    onValueChange = {},
                    label = stringResource(Res.string.lost_field_location),
                    readOnly = true
                )
                AppOutlinedButton(
                    text = stringResource(Res.string.lost_select_location),
                    icon = Icons.Rounded.LocationOn,
                    onClick = { viewState.onAction(AddLostListingViewModel.Action.OpenLocationPicker) }
                )
                AppTextInput(
                    value = viewState.description,
                    onValueChange = { viewState.onAction(AddLostListingViewModel.Action.UpdateDescription(it)) },
                    label = stringResource(Res.string.lost_field_description),
                    singleLine = false,
                    minLines = DESCRIPTION_MIN_LINES
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = AppLayout.ButtonHeight)
                        .clip(MaterialTheme.shapes.small)
                        .toggleable(
                            value = viewState.isVaccinated,
                            role = Role.Checkbox,
                            onValueChange = {
                                viewState.onAction(AddLostListingViewModel.Action.ToggleVaccinated)
                            }
                        )
                        .padding(horizontal = AppSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = viewState.isVaccinated,
                        onCheckedChange = null
                    )
                    Text(
                        text = stringResource(
                            if (viewState.isVaccinated) {
                                CoreRes.string.core_vaccinated
                            } else {
                                CoreRes.string.core_not_vaccinated
                            }
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(start = AppSpacing.sm)
                    )
                }
                AppButton(
                    text = stringResource(Res.string.lost_publish),
                    onClick = { viewState.onAction(AddLostListingViewModel.Action.Submit) },
                    enabled = viewState.canSubmit,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
                Spacer(modifier = Modifier.height(AppSpacing.md))
            }
        }
    }
}
