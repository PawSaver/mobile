package com.pawsaver.app.main.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.ui.graphics.vector.ImageVector
import com.pawsaver.app.adoption.navigation.AdoptionFeedRoute
import com.pawsaver.app.lost.navigation.LostFeedRoute
import com.pawsaver.app.main.resources.Res
import com.pawsaver.app.main.resources.main_tab_adopt
import com.pawsaver.app.main.resources.main_tab_lost
import com.pawsaver.app.main.resources.main_tab_profile
import com.pawsaver.app.profile.navigation.ProfileRoute
import org.jetbrains.compose.resources.StringResource

enum class MainTab(val route: Any, val labelRes: StringResource, val icon: ImageVector) {
    ADOPT(route = AdoptionFeedRoute, labelRes = Res.string.main_tab_adopt, icon = Icons.Rounded.Pets),
    LOST(route = LostFeedRoute, labelRes = Res.string.main_tab_lost, icon = Icons.Rounded.LocationOn),
    PROFILE(route = ProfileRoute, labelRes = Res.string.main_tab_profile, icon = Icons.Rounded.Person)
}
