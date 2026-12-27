package com.pawsaver.app.adoption.ui.screens.add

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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import com.pawsaver.app.adoption.resources.Res
import com.pawsaver.app.adoption.resources.adopt_add_title
import com.pawsaver.app.adoption.resources.adopt_field_birth_date
import com.pawsaver.app.adoption.resources.adopt_field_breed
import com.pawsaver.app.adoption.resources.adopt_field_description
import com.pawsaver.app.adoption.resources.adopt_field_gender
import com.pawsaver.app.adoption.resources.adopt_field_name
import com.pawsaver.app.adoption.resources.adopt_field_type
import com.pawsaver.app.adoption.resources.adopt_field_weight
import com.pawsaver.app.adoption.resources.adopt_publish
import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.Gender
import com.pawsaver.app.ui.components.AppButton
import com.pawsaver.app.ui.components.AppDatePickerField
import com.pawsaver.app.ui.components.AppDropdownField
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
internal fun AddAdoptionListingScreen(viewState: AddAdoptionListingViewModel.ViewState) {
    val launcher = rememberFilePickerLauncher(
        type = FileKitType.Image,
        mode = FileKitMode.Single
    ) { file ->
        viewState.onAction(AddAdoptionListingViewModel.Action.SelectPhoto(file))
    }

    AppScaffold(
        title = stringResource(Res.string.adopt_add_title),
        onNavigateBack = { viewState.onAction(AddAdoptionListingViewModel.Action.NavigateBack) }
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
                    onRemoveImage = { viewState.onAction(AddAdoptionListingViewModel.Action.SelectPhoto(null)) }
                )
                AppTextInput(
                    value = viewState.name,
                    onValueChange = { viewState.onAction(AddAdoptionListingViewModel.Action.UpdateName(it)) },
                    label = stringResource(Res.string.adopt_field_name)
                )
                AppDropdownField(
                    value = viewState.type,
                    onValueChange = { viewState.onAction(AddAdoptionListingViewModel.Action.SelectType(it)) },
                    label = stringResource(Res.string.adopt_field_type),
                    items = AnimalType.entries,
                    itemToString = { it.prettyName() }
                )
                AppDropdownField(
                    value = viewState.breed,
                    onValueChange = { viewState.onAction(AddAdoptionListingViewModel.Action.UpdateBreed(it)) },
                    label = stringResource(Res.string.adopt_field_breed),
                    items = viewState.breeds.filter { it.contains(viewState.breed, ignoreCase = true) },
                    editable = true,
                    textValue = viewState.breed,
                    onTextChange = { viewState.onAction(AddAdoptionListingViewModel.Action.UpdateBreed(it)) }
                )
                AppDropdownField(
                    value = viewState.gender,
                    onValueChange = { viewState.onAction(AddAdoptionListingViewModel.Action.SelectGender(it)) },
                    label = stringResource(Res.string.adopt_field_gender),
                    items = Gender.entries,
                    itemToString = { it.prettyName() }
                )
                AppDatePickerField(
                    value = viewState.birthDate,
                    onDateSelected = { viewState.onAction(AddAdoptionListingViewModel.Action.UpdateBirthDate(it)) },
                    label = stringResource(Res.string.adopt_field_birth_date)
                )
                AppTextInput(
                    value = viewState.weight,
                    onValueChange = { viewState.onAction(AddAdoptionListingViewModel.Action.UpdateWeight(it)) },
                    label = stringResource(Res.string.adopt_field_weight),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                AppTextInput(
                    value = viewState.description,
                    onValueChange = { viewState.onAction(AddAdoptionListingViewModel.Action.UpdateDescription(it)) },
                    label = stringResource(Res.string.adopt_field_description),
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
                                viewState.onAction(AddAdoptionListingViewModel.Action.ToggleVaccinated)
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
                    text = stringResource(Res.string.adopt_publish),
                    onClick = { viewState.onAction(AddAdoptionListingViewModel.Action.Submit) },
                    enabled = viewState.canSubmit
                )
                Spacer(modifier = Modifier.height(AppSpacing.md))
            }
        }
    }
}
