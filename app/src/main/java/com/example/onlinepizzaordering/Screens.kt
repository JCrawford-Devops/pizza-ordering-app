@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.onlinepizzaordering

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/* -------------------- MENU SCREEN -------------------- */

@Composable
fun MenuScreen(
    vm: PizzaViewModel,
    onOpenPizza: (String) -> Unit,
    onOpenCart: () -> Unit
) {
    val s by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Online Pizza") },
                actions = {
                    TextButton(onClick = onOpenCart) {
                        Text("Cart (${s.cartCount})")
                    }
                }
            )
        }
    ) { pad ->

        Box(modifier = Modifier.fillMaxSize()) {

            // 🍕 BACKGROUND IMAGE
            Image(
                painter = painterResource(id = R.drawable.pizzaorderapp),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // CONTENT
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(pad)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(s.menu) { pizza ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenPizza(pizza.id) },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = pizza.imageRes),
                                contentDescription = pizza.name,
                                modifier = Modifier.size(80.dp),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(Modifier.width(12.dp))

                            Column {
                                Text(pizza.name, fontWeight = FontWeight.Bold)
                                Text(pizza.description)
                                Text(money(pizza.basePrice))
                            }
                        }
                    }
                }
            }
        }
    }
}

/* -------------------- PIZZA DETAIL -------------------- */

@Composable
fun PizzaDetailScreen(
    vm: PizzaViewModel,
    onBack: () -> Unit,
    onGoToCart: () -> Unit
) {
    val s by vm.state.collectAsState()
    val pizza = s.selectedPizza ?: return

    val previewItem = CartItem(
        pizza = pizza,
        customization = s.customization,
        quantity = s.quantity
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pizza.name) },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Back") }
                },
                actions = {
                    TextButton(onClick = onGoToCart) {
                        Text("Cart (${s.cartCount})")
                    }
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(pizza.description)

            Text("Size", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PizzaSize.entries.forEach { size ->
                    FilterChip(
                        selected = (s.customization.size == size),
                        onClick = { vm.setSize(size) },
                        label = { Text(size.label) }
                    )
                }
            }

            Text("Crust", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Crust.entries.forEach { crust ->
                    FilterChip(
                        selected = (s.customization.crust == crust),
                        onClick = { vm.setCrust(crust) },
                        label = { Text(crust.label) }
                    )
                }
            }

            Text("Toppings", fontWeight = FontWeight.Bold)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(PizzaData.toppings) { t ->
                    val checked = s.customization.toppings.contains(t.id)
                    Card {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(t.name, fontWeight = FontWeight.SemiBold)
                                Text(money(t.price))
                            }
                            Switch(
                                checked = checked,
                                onCheckedChange = { vm.toggleTopping(t.id) }
                            )
                        }
                    }
                }
            }

            Divider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { vm.decQty() }) { Text("-") }
                    Text("Qty: ${s.quantity}")
                    OutlinedButton(onClick = { vm.incQty() }) { Text("+") }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("Total", fontWeight = FontWeight.Bold)
                    Text(money(previewItem.lineTotal))
                }
            }

            Button(
                onClick = {
                    vm.addToCart()
                    onGoToCart()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add to Cart")
            }
        }
    }
}

/* -------------------- CART SCREEN -------------------- */

@Composable
fun CartScreen(
    vm: PizzaViewModel,
    onBack: () -> Unit,
    onCheckout: () -> Unit
) {
    val s by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cart") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Back") }
                }
            )
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (s.cart.isEmpty()) {
                Text("Your cart is empty.")
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(s.cart.indices.toList()) { idx ->
                        val item = s.cart[idx]
                        Card {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(item.pizza.name, fontWeight = FontWeight.Bold)
                                Text("${item.customization.size.label} • ${item.customization.crust.label}")

                                val toppings = PizzaData.toppings
                                    .filter { item.customization.toppings.contains(it.id) }
                                    .joinToString { it.name }

                                if (toppings.isNotBlank()) {
                                    Text("Toppings: $toppings")
                                }

                                Text("Qty: ${item.quantity}")
                                Text("Line: ${money(item.lineTotal)}")

                                Spacer(Modifier.height(8.dp))

                                TextButton(onClick = { vm.removeCartItem(idx) }) {
                                    Text("Remove")
                                }
                            }
                        }
                    }
                }

                Divider()

                Text("Total: ${money(s.total)}", fontWeight = FontWeight.Bold)

                Button(
                    onClick = { vm.checkout(); onCheckout() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Checkout")
                }
            }
        }
    }
}

/* -------------------- CHECKOUT SCREEN -------------------- */

@Composable
fun CheckoutScreen(
    vm: PizzaViewModel,
    onDone: () -> Unit
) {
    val s by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Checkout") })
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .padding(pad)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Order Confirmed ✅", fontWeight = FontWeight.Bold)
            Text("Order #: ${s.lastOrderId ?: "—"}")
            Button(onClick = onDone) {
                Text("Back to Menu")
            }
        }
    }
}
