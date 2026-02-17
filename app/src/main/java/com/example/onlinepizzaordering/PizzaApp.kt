package com.example.onlinepizzaordering

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

object Routes {
    const val Menu = "menu"
    const val Details = "details"
    const val Cart = "cart"
    const val Checkout = "checkout"
}

@Composable
fun PizzaApp(vm: PizzaViewModel) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.Menu) {

        composable(Routes.Menu) {
            MenuScreen(
                vm = vm,
                onOpenPizza = { pizzaId ->
                    vm.openPizza(pizzaId)
                    nav.navigate(Routes.Details)
                },
                onOpenCart = { nav.navigate(Routes.Cart) }
            )
        }

        composable(Routes.Details) {
            PizzaDetailScreen(
                vm = vm,
                onBack = { nav.popBackStack() },
                onGoToCart = { nav.navigate(Routes.Cart) }
            )
        }

        composable(Routes.Cart) {
            CartScreen(
                vm = vm,
                onBack = { nav.popBackStack() },
                onCheckout = { nav.navigate(Routes.Checkout) }
            )
        }

        composable(Routes.Checkout) {
            CheckoutScreen(
                vm = vm,
                onDone = {
                    // Go back to menu after checkout
                    nav.popBackStack(Routes.Menu, inclusive = false)
                }
            )
        }
    }
}

