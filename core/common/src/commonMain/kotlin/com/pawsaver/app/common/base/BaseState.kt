package com.pawsaver.app.common.base

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable

@Stable
@Immutable
abstract class BaseState<Action : BaseAction> {
    abstract val onAction: (Action) -> Unit
}
