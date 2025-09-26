package com.sixflags.android.gaming.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType.Companion.IntType
import androidx.navigation.NavType.Companion.LongType
import androidx.navigation.NavType.Companion.StringType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sixflags.android.core.ui.extensions.argument
import com.sixflags.android.core.ui.navigation.Destination
import com.sixflags.android.core.ui.navigation.Graph
import com.sixflags.android.gaming.navigation.GamingArgs.AGE
import com.sixflags.android.gaming.navigation.GamingArgs.BOOKING_ID
import com.sixflags.android.gaming.navigation.GamingArgs.EMAIL
import com.sixflags.android.gaming.navigation.GamingArgs.FIRST_NAME
import com.sixflags.android.gaming.navigation.GamingArgs.LAST_NAME
import com.sixflags.android.gaming.navigation.GamingArgs.PHONE
import com.sixflags.android.gaming.navigation.GamingArgs.STATION_TYPE
import com.sixflags.android.gaming.navigation.GamingDestination.BookTimeSlot
import com.sixflags.android.gaming.navigation.GamingDestination.Confirmation
import com.sixflags.android.gaming.navigation.GamingDestination.Signup
import com.sixflags.android.gaming.screens.GamingConfirmationScreen
import com.sixflags.android.gaming.screens.GamingSignupScreen
import com.sixflags.android.gaming.screens.TimeSlotSelectionScreen
import com.sixflags.kmp.core.ui.presentation.ext.salientViewModel
import com.sixflags.kmp.gaming.presentation.confirmation.GamingConfirmationViewModel
import com.sixflags.kmp.gaming.presentation.schedule.TimeSlotSelectionViewModel
import com.sixflags.kmp.gaming.presentation.signup.GamingSignupViewModel
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupNavigation.SlotSelection

sealed class GamingDestination {

    object Signup : Destination("registration")

    object BookTimeSlot :
        Destination("book-time-slot/{$FIRST_NAME}/{$LAST_NAME}/{$AGE}/{$EMAIL}/{$PHONE}/{$STATION_TYPE}") {
        fun createRoute(graph: Graph, slotSelection: SlotSelection): String {
            return with(slotSelection) {
                "${graph.route}/book-time-slot/$firstName/$lastName/$age/$email/$phone/$stationType"
            }
        }
    }

    object Confirmation : Destination("confirmation/{$BOOKING_ID}") {
        fun createRoute(graph: Graph, id: Long): String {
            return "${graph.route}/confirmation/$id"
        }
    }
}

fun NavGraphBuilder.addGamingSignupScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateToSlotSelection: (SlotSelection) -> Unit,
    navigateBack: () -> Unit,
) {
    composable(route = Signup.createRoute(graph)) { navEntry ->
        val viewModel: GamingSignupViewModel by navEntry.salientViewModel()
        toggleBottomNav(false)
        GamingSignupScreen(
            viewModel = viewModel,
            navigateBack = navigateBack,
            navigateToSlotSelection = navigateToSlotSelection,
        )
    }
}

private object GamingArgs {
    const val FIRST_NAME = "firstName"
    const val LAST_NAME = "lastName"
    const val AGE = "age"
    const val EMAIL = "email"
    const val PHONE = "phone"
    const val STATION_TYPE = "stationType"
    const val BOOKING_ID = "id"
}

fun NavGraphBuilder.addBookTimeSlotScreen(
    graph: Graph,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateBack: () -> Unit,
    navigateToConfirmation: (Long) -> Unit,
) {
    composable(
        route = BookTimeSlot.createRoute(graph),
        arguments = listOf(
            navArgument(name = FIRST_NAME) { type = StringType },
            navArgument(name = LAST_NAME) { type = StringType },
            navArgument(name = AGE) { type = IntType },
            navArgument(name = EMAIL) { type = StringType },
            navArgument(name = PHONE) { type = StringType },
            navArgument(name = STATION_TYPE) { type = IntType },
        ),
    ) { navEntry ->
        val firstName: String = navEntry.argument(FIRST_NAME)
        val lastName: String = navEntry.argument(LAST_NAME)
        val age: Int = navEntry.argument(AGE)
        val email: String = navEntry.argument(EMAIL)
        val phone: String = navEntry.argument(PHONE)
        val stationType: Int = navEntry.argument(STATION_TYPE)

        val viewModel: TimeSlotSelectionViewModel by navEntry.salientViewModel(
            TimeSlotSelectionViewModel.Args(firstName, lastName, age, email, phone, stationType),
        )
        toggleBottomNav(false)
        TimeSlotSelectionScreen(
            viewModel = viewModel,
            navigateBack = navigateBack,
            navigateToConfirmationScreen = navigateToConfirmation,
        )
    }
}

fun NavGraphBuilder.addConfirmationScreen(
    graph: Graph,
    navigateToSignUp: () -> Unit,
    navigateToPasses: () -> Unit,
) {
    composable(
        route = Confirmation.createRoute(graph),
        arguments = listOf(
            navArgument(BOOKING_ID) { type = LongType },
        ),
    ) { navEntry ->
        val bookingId: Long = navEntry.argument(BOOKING_ID)
        val viewModel: GamingConfirmationViewModel by navEntry.salientViewModel(
            GamingConfirmationViewModel.Args(id = bookingId),
        )
        GamingConfirmationScreen(
            viewModel = viewModel,
            navigateToSignup = navigateToSignUp,
            navigateToPasses = navigateToPasses,
        )
    }
}

fun NavGraphBuilder.addGamingHouseScreens(
    graph: Graph,
    navController: NavHostController,
    toggleBottomNav: (show: Boolean) -> Unit,
    navigateToPasses: () -> Unit,
) {
    addGamingSignupScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
        navigateToSlotSelection = {
            navController.navigate(BookTimeSlot.createRoute(graph, it))
        },
    )
    addBookTimeSlotScreen(
        graph = graph,
        toggleBottomNav = toggleBottomNav,
        navigateBack = navController::navigateUp,
        navigateToConfirmation = { bookingId ->
            navController.navigate(Confirmation.createRoute(graph, bookingId)) {
                popUpTo(Signup.createRoute(graph)) {
                    inclusive = true
                }
            }
        },
    )
    addConfirmationScreen(
        graph = graph,
        // The backstack is already popped when on confirmation screen, so navigating up will navigate
        // to the park home screen
        navigateToSignUp = {
            navController.navigateUp()
            navController.navigate(Signup.createRoute(graph))
        },
        navigateToPasses = {
            navController.navigateUp()
            navigateToPasses()
        },
    )
}
