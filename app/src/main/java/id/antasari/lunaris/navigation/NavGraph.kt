package id.antasari.lunaris.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.NavType
import id.antasari.lunaris.ui.*

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = "splash") {

        // 🏁 Splash Screen
        composable("splash") {
            SplashScreen(navController)
        }

        // 🙋 Enter Name Screen
        composable("enter_name") {
            EnterNameScreen(navController)
        }

        // 🧭 List Catatan (dengan optional parameter user)
        composable(
            route = "$ROUTE_LIST?user={user}",
            arguments = listOf(
                navArgument("user") {
                    type = NavType.StringType
                    defaultValue = ""
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val user = backStackEntry.arguments?.getString("user") ?: ""
            ListScreen(navController = navController, userName = user)
        }

        // 📝 Form Catatan (edit / baru)
        composable(
            route = "$ROUTE_FORM?mode={mode}&timestamp={timestamp}",
            arguments = listOf(
                navArgument("mode") {
                    type = NavType.StringType
                    defaultValue = "new"
                },
                navArgument("timestamp") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val modeArg = backStackEntry.arguments?.getString("mode") ?: "new"
            val timestampArg = backStackEntry.arguments?.getLong("timestamp") ?: -1L
            FormScreen(
                navController = navController,
                mode = modeArg,
                timestamp = if (timestampArg != -1L) timestampArg else null
            )
        }

        // 📜 Catatan Tersimpan
        composable(ROUTE_VIEW) {
            ViewSavedScreen(navController = navController)
        }
    }
}
