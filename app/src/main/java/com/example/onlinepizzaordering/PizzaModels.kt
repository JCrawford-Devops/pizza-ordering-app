package com.example.onlinepizzaordering

data class Pizza(
    val id: String,
    val name: String,
    val description: String,
    val basePrice: Double,
    val imageRes: Int
)
enum class PizzaSize(val label: String, val multiplier: Double) {
    Small("Small", 0.90),
    Medium("Medium", 1.00),
    Large("Large", 1.20)
}

enum class Crust(val label: String, val extra: Double) {
    Thin("Thin", 0.00),
    HandTossed("Hand-tossed", 1.00),
    DeepDish("Deep Dish", 2.00)
}

data class Topping(
    val id: String,
    val name: String,
    val price: Double
)

data class PizzaCustomization(
    val size: PizzaSize = PizzaSize.Medium,
    val crust: Crust = Crust.HandTossed,
    val toppings: Set<String> = emptySet() // store topping ids
)

data class CartItem(
    val pizza: Pizza,
    val customization: PizzaCustomization,
    val quantity: Int
) {
    val unitPrice: Double get() {
        val toppingsTotal = PizzaData.toppings
            .filter { customization.toppings.contains(it.id) }
            .sumOf { it.price }

        return (pizza.basePrice * customization.size.multiplier) + customization.crust.extra + toppingsTotal
    }

    val lineTotal: Double get() = unitPrice * quantity
}

object PizzaData {
    val menu = listOf(
        Pizza("pep", "Pepperoni", "Classic pepperoni & cheese", 10.99, R.drawable.pepperoni),
        Pizza("mar", "Margherita", "Fresh basil & mozzarella", 11.49, R.drawable.margherita),
        Pizza("bbq", "BBQ Chicken", "BBQ sauce, chicken, onion", 12.99, R.drawable.bbq_chicken),
        Pizza("veg", "Veggie", "Peppers, olives, mushrooms", 11.99, R.drawable.veggie),
    )

    val toppings = listOf(
        Topping("top_pep", "Extra Pepperoni", 1.50),
        Topping("top_mush", "Mushrooms", 1.00),
        Topping("top_onion", "Onions", 0.75),
        Topping("top_olive", "Black Olives", 1.00),
        Topping("top_jal", "Jalapeños", 0.85),
        Topping("top_xcheese", "Extra Cheese", 1.25),
    )
}

