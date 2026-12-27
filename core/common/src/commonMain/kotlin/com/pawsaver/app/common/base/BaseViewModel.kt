package com.pawsaver.app.common.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

abstract class BaseViewModel<Event : Any, State : BaseState<Action>, Action : BaseAction> : ViewModel() {
    private val _state by lazy { MutableStateFlow(getInitialState()) }
    val state: StateFlow<State> by lazy { _state.asStateFlow() }

    private val _events = MutableSharedFlow<Event>()
    val events: SharedFlow<Event> = _events.asSharedFlow()

    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _actions = MutableSharedFlow<Action>()

    init {
        viewModelScope.launch {
            _actions.collectLatest { action ->
                handleAction(action)
            }
        }
    }

    protected open fun handleError(throwable: Throwable) {
        hideLoading()
        viewModelScope.launch {
            _error.emit(throwable.message.orEmpty())
        }
    }

    fun clearError() {
        _error.value = ""
    }

    protected fun showLoading() {
        _isLoading.value = true
    }

    protected fun hideLoading() {
        _isLoading.value = false
    }

    protected abstract fun getInitialState(): State

    abstract fun handleAction(action: Action)

    protected fun updateState(reducer: (State) -> State) {
        _state.update { reducer(it) }
    }

    protected fun sendAction(action: Action) {
        viewModelScope.launch {
            _actions.emit(action)
        }
    }

    protected fun sendEvent(event: Event) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }
}
