package com.pawsaver.app.lost.ui.screens.add

import androidx.lifecycle.viewModelScope
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import com.pawsaver.app.common.utils.formatAndValidateDate
import com.pawsaver.app.common.utils.formatAndValidateWeight
import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.Gender
import com.pawsaver.app.data.model.NewLostListing
import com.pawsaver.app.lost.domain.usecases.AddLostListingUseCase
import com.pawsaver.app.lost.domain.usecases.GetLostSpeciesUseCase
import com.pawsaver.app.lost.domain.usecases.ReverseGeocodeUseCase
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.launch

internal class AddLostListingViewModel(
    private val addListingUseCase: AddLostListingUseCase,
    private val getSpeciesUseCase: GetLostSpeciesUseCase,
    private val reverseGeocodeUseCase: ReverseGeocodeUseCase
) : BaseViewModel<
    AddLostListingViewModel.Event,
    AddLostListingViewModel.ViewState,
    AddLostListingViewModel.Action
    >() {

    init {
        fetchBreeds(AnimalType.DOG)
    }

    override fun getInitialState(): ViewState = ViewState(onAction = ::sendAction)

    override fun handleAction(action: Action) {
        when (action) {
            Action.NavigateBack -> sendEvent(Event.NavigateBack)

            Action.OpenLocationPicker -> sendEvent(Event.NavigateToLocationPicker)

            is Action.SetPickedLocation -> onLocationPicked(action.latitude, action.longitude)

            is Action.UpdateName -> updateState { it.copy(name = action.value) }

            is Action.SelectType -> {
                updateState { it.copy(type = action.type, breed = "") }
                fetchBreeds(action.type)
            }

            is Action.UpdateBreed -> updateState { it.copy(breed = action.value) }

            is Action.SelectGender -> updateState { it.copy(gender = action.gender) }

            is Action.UpdateBirthDate -> updateState { it.copy(birthDate = action.value.formatAndValidateDate()) }

            is Action.UpdateLastSeenDate -> updateState { it.copy(lastSeenDate = action.value.formatAndValidateDate()) }

            is Action.UpdateWeight -> updateState { it.copy(weight = action.value.formatAndValidateWeight()) }

            is Action.UpdateDescription -> updateState { it.copy(description = action.value) }

            Action.ToggleVaccinated -> updateState { it.copy(isVaccinated = !it.isVaccinated) }

            is Action.SelectPhoto -> updateState { it.copy(photo = action.photo) }

            Action.Submit -> submit()
        }
    }

    private fun onLocationPicked(lat: Double, lon: Double) {
        updateState { it.copy(latitude = lat, longitude = lon) }
        viewModelScope.launch {
            val address = reverseGeocodeUseCase(lat, lon)
            updateState { it.copy(address = address.ifBlank { "$lat, $lon" }) }
        }
    }

    private fun fetchBreeds(type: AnimalType) {
        viewModelScope.launch {
            getSpeciesUseCase(type)
                .onSuccess { list -> updateState { it.copy(breeds = list) } }
        }
    }

    private fun submit() {
        val current = state.value
        val lat = current.latitude ?: return
        val lon = current.longitude ?: return
        val weightDouble = current.weight.toDoubleOrNull() ?: 0.0
        viewModelScope.launch {
            showLoading()
            val bytes = current.photo?.readBytes() ?: byteArrayOf()
            val photoName = current.photo?.name ?: "lost_pet.jpg"
            addListingUseCase(
                NewLostListing(
                    name = current.name.trim(),
                    type = current.type,
                    breed = current.breed.trim(),
                    birthDate = current.birthDate.trim(),
                    weight = weightDouble,
                    gender = current.gender,
                    photoBytes = bytes,
                    photoName = photoName,
                    description = current.description.trim(),
                    isVaccinated = current.isVaccinated,
                    latitude = lat,
                    longitude = lon,
                    lastSeenDate = current.lastSeenDate.trim()
                )
            ).onSuccess {
                hideLoading()
                sendEvent(Event.Published)
            }.onFailure { handleError(it) }
        }
    }

    sealed interface Event {
        data object NavigateBack : Event
        data object NavigateToLocationPicker : Event
        data object Published : Event
    }

    sealed class Action : BaseAction() {
        data object NavigateBack : Action()
        data object OpenLocationPicker : Action()
        data class SetPickedLocation(val latitude: Double, val longitude: Double) : Action()
        data class UpdateName(val value: String) : Action()
        data class SelectType(val type: AnimalType) : Action()
        data class UpdateBreed(val value: String) : Action()
        data class SelectGender(val gender: Gender) : Action()
        data class UpdateBirthDate(val value: String) : Action()
        data class UpdateLastSeenDate(val value: String) : Action()
        data class UpdateWeight(val value: String) : Action()
        data class UpdateDescription(val value: String) : Action()
        data object ToggleVaccinated : Action()
        data class SelectPhoto(val photo: PlatformFile?) : Action()
        data object Submit : Action()
    }

    data class ViewState(
        val name: String = "",
        val type: AnimalType = AnimalType.DOG,
        val breed: String = "",
        val breeds: List<String> = emptyList(),
        val gender: Gender = Gender.MALE,
        val birthDate: String = "",
        val lastSeenDate: String = "",
        val weight: String = "",
        val description: String = "",
        val isVaccinated: Boolean = false,
        val latitude: Double? = null,
        val longitude: Double? = null,
        val address: String = "",
        val photo: PlatformFile? = null,
        override val onAction: (Action) -> Unit = {}
    ) : BaseState<Action>() {
        val canSubmit: Boolean
            get() = name.isNotBlank() &&
                breed.isNotBlank() &&
                birthDate.isNotBlank() &&
                lastSeenDate.isNotBlank() &&
                weight.isNotBlank() &&
                description.isNotBlank() &&
                latitude != null &&
                longitude != null
    }
}
