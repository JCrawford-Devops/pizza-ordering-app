package com.example.onlinepizzaordering

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class PizzaUiState(
    val menu: List<Pizza> = PizzaData.menu,

    val selectedPizzaId: String? = null,
    val customization: PizzaCustomization = PizzaCustomization(),
    val quantity: Int = 1,

    val cart: List<CartItem> = emptyList(),
    val lastOrderId: String? = null
) {
    val selectedPizza: Pizza? get() = menu.find { it.id == selectedPizzaId }
    val cartCount: Int get() = cart.sumOf { it.quantity }
    val total: Double get() = cart.sumOf { it.lineTotal }
}

class PizzaViewModel : ViewModel() {
    private val _state = MutableStateFlow(PizzaUiState())
    val state: StateFlow<PizzaUiState> = _state

    fun openPizza(pizzaId: String) {
        _state.update {
            it.copy(
                selectedPizzaId = pizzaId,
                customization = PizzaCustomization(), // reset default each time
                quantity = 1
            )
        }
    }

    fun setSize(size: PizzaSize) {
        _state.update { it.copy(customization = it.customization.copy(size = size)) }
    }

    fun setCrust(crust: Crust) {
        _state.update { it.copy(customization = it.customization.copy(crust = crust)) }
    }

    fun toggleTopping(toppingId: String) {
        _state.update { s ->
            val current = s.customization.toppings.toMutableSet()
            if (current.contains(toppingId)) current.remove(toppingId) else current.add(toppingId)
            s.copy(customization = s.customization.copy(toppings = current))
        }
    }

    fun incQty() = _state.update { it.copy(quantity = it.quantity + 1) }
    fun decQty() = _state.update { it.copy(quantity = (it.quantity - 1).coerceAtLeast(1)) }

    fun addToCart() {
        val s = _state.value
        val pizza = s.selectedPizza ?: return

        val newItem = CartItem(
            pizza = pizza,
            customization = s.customization,
            quantity = s.quantity
        )

        _state.update { it.copy(cart = it.cart + newItem) }
    }

    fun removeCartItem(index: Int) {
        _state.update { s ->
            if (index !in s.cart.indices) s
            else s.copy(cart = s.cart.toMutableList().also { it.removeAt(index) })
        }
    }

    fun checkout() {
        _state.update { it.copy(cart = emptyList(), lastOrderId = "PZ-${(1000..9999).random()}") }
    }
}

