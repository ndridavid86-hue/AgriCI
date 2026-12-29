package com.example.ui.screens.farm

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.farm.RoleArchetype
import com.example.farm.resolveRoleArchetype

@Composable
fun RoleDashboardSection(
  data: RoleDashboardData,
  actions: RoleDashboardActions,
  modifier: Modifier = Modifier,
) {
  val archetype = remember(data.userRole) { resolveRoleArchetype(data.userRole) }
  when (archetype) {
    RoleArchetype.AGRICULTEUR -> ProducerDashboard(data = data, actions = actions, modifier = modifier)
    RoleArchetype.ACHETEUR -> BuyerDashboard(data = data, actions = actions, modifier = modifier)
    RoleArchetype.FOURNISSEUR -> SupplierDashboard(data = data, actions = actions, modifier = modifier)
    RoleArchetype.AGRONOME -> AgronomistDashboard(data = data, actions = actions, modifier = modifier)
  }
}
