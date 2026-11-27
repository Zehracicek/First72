package com.first72.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.first72.R
import com.first72.data.guideById
import com.first72.ui.assistant.AiAssistantScreen
import com.first72.ui.checklist.ChecklistScreen
import com.first72.ui.components.BrandMark
import com.first72.ui.components.BrandWordmark
import com.first72.ui.family.FamilyPlanScreen
import com.first72.ui.first72.First72HoursScreen
import com.first72.ui.guides.GuideDetailScreen
import com.first72.ui.guides.GuidesScreen
import com.first72.ui.home.HomeScreen
import com.first72.ui.kit.EmergencyKitScreen
import com.first72.ui.navigation.Routes
import com.first72.ui.offline.OfflineCenterScreen
import com.first72.ui.settings.SettingsScreen
import com.first72.ui.sos.SosSafetyScreen
import com.first72.ui.theme.BrandNavy
import com.first72.ui.theme.BrandNavyContainer
import com.first72.ui.theme.CardWhite
import com.first72.ui.theme.OnSoftMuted


private data class TopLevelDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
)

@Composable
private fun topLevelDestinations(): List<TopLevelDestination> = listOf(
    TopLevelDestination(Routes.HOME, R.string.nav_home, Icons.Filled.Home),
    TopLevelDestination(Routes.GUIDES, R.string.nav_guides, Icons.Filled.Info),
    TopLevelDestination(Routes.CHECKLIST, R.string.nav_checklist, Icons.Filled.CheckCircle),
    TopLevelDestination(Routes.AI_ASSISTANT, R.string.nav_ai, Icons.Filled.Star),
    TopLevelDestination(Routes.SETTINGS, R.string.nav_settings, Icons.Filled.Settings),
)

@Composable
private fun screenTitleRes(currentRoute: String?): Int = when {
    currentRoute == Routes.HOME -> R.string.title_first72
    currentRoute == Routes.GUIDES -> R.string.nav_guides
    currentRoute?.startsWith("guides/") == true -> R.string.title_guide
    currentRoute == Routes.CHECKLIST -> R.string.nav_checklist
    currentRoute == Routes.EMERGENCY_KIT -> R.string.title_emergency_kit
    currentRoute == Routes.AI_ASSISTANT -> R.string.title_ai_assistant
    currentRoute == Routes.SETTINGS -> R.string.settings_title
    currentRoute == Routes.FIRST_72_HOURS -> R.string.title_first_72_hours
    currentRoute == Routes.FAMILY_PLAN -> R.string.title_family_plan
    currentRoute == Routes.OFFLINE_CENTER -> R.string.title_offline_center
    currentRoute == Routes.SOS_SAFETY -> R.string.title_sos_safety
    else -> R.string.title_first72
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun First72App(
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route
    val destinations = topLevelDestinations()
    val isSos = currentRoute == Routes.SOS_SAFETY
    val showBottomBar = !isSos && destinations.any { it.route == currentRoute }
    val showTopBar = !isSos
    val title = stringResource(screenTitleRes(currentRoute))
    val backCd = stringResource(R.string.cd_back)
    val canNavigateUp = currentRoute == Routes.EMERGENCY_KIT ||
        currentRoute == Routes.FIRST_72_HOURS ||
        currentRoute == Routes.FAMILY_PLAN ||
        currentRoute == Routes.OFFLINE_CENTER ||
        currentRoute?.startsWith("guides/") == true

    fun goTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (showTopBar) {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (currentRoute == Routes.HOME) {
                                BrandMark(size = 28.dp)
                                BrandWordmark(
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            } else {
                                Text(
                                    text = title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        if (canNavigateUp) {
                            IconButton(
                                onClick = { navController.navigateUp() },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = backCd,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                // Keep all 5 destinations; restyle to mockup navy language (do not drop Checklist/AI).
                NavigationBar(
                    containerColor = CardWhite,
                    contentColor = BrandNavy,
                    tonalElevation = 2.dp,
                ) {
                    destinations.forEach { destination ->
                        val selected = currentDestination
                            ?.hierarchy
                            ?.any { it.route == destination.route } == true
                        val label = stringResource(destination.labelRes)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { goTopLevel(destination.route) },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = label,
                                    modifier = Modifier.size(22.dp),
                                )
                            },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = BrandNavy,
                                selectedTextColor = BrandNavy,
                                indicatorColor = BrandNavyContainer,
                                unselectedIconColor = OnSoftMuted,
                                unselectedTextColor = OnSoftMuted,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onOpenGuides = { goTopLevel(Routes.GUIDES) },
                    onOpenGuide = { guideId ->
                        navController.navigate(Routes.guideDetail(guideId))
                    },
                    onOpenChecklist = { goTopLevel(Routes.CHECKLIST) },
                    onOpenEmergencyKit = {
                        navController.navigate(Routes.EMERGENCY_KIT)
                    },
                    onOpenAiAssistant = { goTopLevel(Routes.AI_ASSISTANT) },
                    onOpenFirst72Hours = {
                        navController.navigate(Routes.FIRST_72_HOURS)
                    },
                    onOpenFamilyPlan = {
                        navController.navigate(Routes.FAMILY_PLAN)
                    },
                    onOpenSosSafety = {
                        navController.navigate(Routes.SOS_SAFETY)
                    },
                )
            }
            composable(Routes.GUIDES) {
                GuidesScreen(
                    onOpenGuide = { guideId ->
                        navController.navigate(Routes.guideDetail(guideId))
                    },
                )
            }
            composable(
                route = Routes.GUIDE_DETAIL,
                arguments = listOf(navArgument("guideId") { type = NavType.StringType }),
            ) { entry ->
                val guideId = entry.arguments?.getString("guideId").orEmpty()
                val guide = guideById(guideId)
                if (guide != null) {
                    GuideDetailScreen(guide = guide)
                } else {
                    GuidesScreen(
                        onOpenGuide = { id ->
                            navController.navigate(Routes.guideDetail(id))
                        },
                    )
                }
            }
            composable(Routes.CHECKLIST) {
                ChecklistScreen()
            }
            composable(Routes.EMERGENCY_KIT) {
                EmergencyKitScreen()
            }
            composable(Routes.AI_ASSISTANT) {
                AiAssistantScreen()
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    onOpenOfflineCenter = {
                        navController.navigate(Routes.OFFLINE_CENTER)
                    },
                    onOpenFamilyPlan = {
                        navController.navigate(Routes.FAMILY_PLAN)
                    },
                )
            }
            composable(Routes.FIRST_72_HOURS) {
                First72HoursScreen(
                    onOpenGuide = {
                        navController.navigate(Routes.guideDetail("first_72_hours"))
                    },
                )
            }
            composable(Routes.FAMILY_PLAN) {
                FamilyPlanScreen()
            }
            composable(Routes.OFFLINE_CENTER) {
                OfflineCenterScreen()
            }
            composable(Routes.SOS_SAFETY) {
                SosSafetyScreen(
                    onExit = { navController.navigateUp() },
                    onOpenAiAssistant = { goTopLevel(Routes.AI_ASSISTANT) },
                    onOpenFamilyPlan = { navController.navigate(Routes.FAMILY_PLAN) },
                    onOpenGuide = { guideId ->
                        navController.navigate(Routes.guideDetail(guideId))
                    },
                )
            }
        }
    }
}