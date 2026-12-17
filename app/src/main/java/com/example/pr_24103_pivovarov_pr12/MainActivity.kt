
package com.example.pr_24103_pivovarov_pr12

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val price: Int,
    val imageRes: Int,
    val category: String
)

private val products = listOf(
    Product(
        1,
        "iphone 17 ",
        "Современный смартфон с ярким экраном, качественной камерой и высокой производительностью.",
        87990,
        R.drawable.phone,
        "Телефоны"
    ),
    Product(
        2,
        "airpods max",
        "Удобные наушники с чистым звучанием и комфортной посадкой.",
        25000,
        R.drawable.headphones,
        "Аксессуары"
    ),
    Product(
        3,
        "lucikrasbilaipad",
        "Универсальный планшет для работы, учёбы и развлечений.",
        18000,
        R.drawable.tablet,
        "Планшеты"
    ),
    Product(
        4,
        "Ноутбук",
        "Производительный ноутбук для работы, учёбы и повседневных задач.",
        55000,
        R.drawable.laptop,
        "Компьютеры"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                CatalogApp()
            }
        }
    }
}

@Composable
fun CatalogApp() {
    val context = LocalContext.current
    val preferences = remember {
        context.getSharedPreferences("catalog_cart", 0)
    }

    // Корзина загружается из памяти устройства
    val cart = remember {
        mutableStateMapOf<Int, Int>().apply {
            val savedCart = preferences.getString("items", "") ?: ""

            if (savedCart.isNotBlank()) {
                savedCart.split(",").forEach { item ->
                    val parts = item.split(":")
                    if (parts.size == 2) {
                        val id = parts[0].toIntOrNull()
                        val quantity = parts[1].toIntOrNull()

                        if (id != null && quantity != null && quantity > 0) {
                            this[id] = quantity
                        }
                    }
                }
            }
        }
    }

    // Сохраняем корзину при каждом изменении
    LaunchedEffect(cart.toMap()) {
        val savedCart = cart.entries.joinToString(",") {
            "${it.key}:${it.value}"
        }

        preferences.edit()
            .putString("items", savedCart)
            .apply()
    }

    val favorites = remember { mutableStateListOf<Int>() }

    var currentScreen by remember { mutableStateOf("catalog") }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }

    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Все") }
    var sortAscending by remember { mutableStateOf(true) }

    var showOrderDialog by remember { mutableStateOf(false) }
    var orderMessage by remember { mutableStateOf(false) }

    val categories = listOf(
        "Все",
        "Телефоны",
        "Аксессуары",
        "Планшеты",
        "Компьютеры"
    )

    fun addToCart(productId: Int) {
        cart[productId] = (cart[productId] ?: 0) + 1
    }

    fun changeQuantity(productId: Int, change: Int) {
        val newQuantity = (cart[productId] ?: 0) + change

        if (newQuantity <= 0) {
            cart.remove(productId)
        } else {
            cart[productId] = newQuantity
        }
    }

    fun toggleFavorite(productId: Int) {
        if (favorites.contains(productId)) {
            favorites.remove(productId)
        } else {
            favorites.add(productId)
        }
    }

    val cartCount = cart.values.sum()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentScreen == "catalog",
                    onClick = {
                        currentScreen = "catalog"
                        selectedProduct = null
                    },
                    icon = { Text("🏠") },
                    label = { Text("Каталог") }
                )

                NavigationBarItem(
                    selected = currentScreen == "favorites",
                    onClick = {
                        currentScreen = "favorites"
                        selectedProduct = null
                    },
                    icon = { Text("❤") },
                    label = { Text("Избранное") }
                )

                NavigationBarItem(
                    selected = currentScreen == "cart",
                    onClick = {
                        currentScreen = "cart"
                        selectedProduct = null
                    },
                    icon = { Text("🛒") },
                    label = { Text("Корзина ($cartCount)") }
                )
            }
        }
    ) { padding ->

        when {
            selectedProduct != null -> {
                ProductDetailsScreen(
                    product = selectedProduct!!,
                    isFavorite = favorites.contains(selectedProduct!!.id),
                    onBack = { selectedProduct = null },
                    onFavorite = { toggleFavorite(selectedProduct!!.id) },
                    onAddToCart = { addToCart(selectedProduct!!.id) }
                )
            }

            currentScreen == "catalog" -> {
                CatalogScreen(
                    modifier = Modifier.padding(padding),
                    searchText = searchText,
                    onSearchChange = { searchText = it },
                    categories = categories,
                    selectedCategory = selectedCategory,
                    onCategoryChange = { selectedCategory = it },
                    sortAscending = sortAscending,
                    onSortChange = { sortAscending = !sortAscending },
                    favorites = favorites,
                    onFavorite = { toggleFavorite(it) },
                    onProductClick = { selectedProduct = it },
                    onAddToCart = { addToCart(it) }
                )
            }

            currentScreen == "favorites" -> {
                FavoritesScreen(
                    modifier = Modifier.padding(padding),
                    favorites = favorites,
                    onFavorite = { toggleFavorite(it) },
                    onProductClick = { selectedProduct = it },
                    onAddToCart = { addToCart(it) }
                )
            }

            currentScreen == "cart" -> {
                CartScreen(
                    modifier = Modifier.padding(padding),
                    cart = cart,
                    onChangeQuantity = { id, change ->
                        changeQuantity(id, change)
                    },
                    onCheckout = {
                        showOrderDialog = true
                    }
                )
            }
        }
    }

    if (showOrderDialog) {
        AlertDialog(
            onDismissRequest = { showOrderDialog = false },
            title = { Text("Оформление заказа") },
            text = {
                Text("Вы действительно хотите оформить заказ?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        cart.clear()
                        showOrderDialog = false
                        orderMessage = true
                    }
                ) {
                    Text("Оформить")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showOrderDialog = false }
                ) {
                    Text("Отмена")
                }
            }
        )
    }

    if (orderMessage) {
        AlertDialog(
            onDismissRequest = { orderMessage = false },
            title = { Text("Заказ оформлен!") },
            text = {
                Text("Спасибо за покупку! Ваш заказ успешно оформлен.")
            },
            confirmButton = {
                TextButton(
                    onClick = { orderMessage = false }
                ) {
                    Text("Отлично")
                }
            }
        )
    }
}

@Composable
fun CatalogScreen(
    modifier: Modifier = Modifier,
    searchText: String,
    onSearchChange: (String) -> Unit,
    categories: List<String>,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    sortAscending: Boolean,
    onSortChange: () -> Unit,
    favorites: List<Int>,
    onFavorite: (Int) -> Unit,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Int) -> Unit
) {
    val filteredProducts = products
        .filter {
            it.name.contains(searchText, ignoreCase = true)
        }
        .filter {
            selectedCategory == "Все" || it.category == selectedCategory
        }
        .let {
            if (sortAscending) it.sortedBy { product -> product.price }
            else it.sortedByDescending { product -> product.price }
        }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Каталог товаров",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        OutlinedTextField(
            value = searchText,
            onValueChange = onSearchChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Поиск товаров") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Категории",
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onCategoryChange(category) },
                    label = { Text(category) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onSortChange,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (sortAscending) {
                    "Сортировка: сначала дешевле ↑"
                } else {
                    "Сортировка: сначала дороже ↓"
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Найдено товаров: ${filteredProducts.size}",
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Товары не найдены")
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredProducts, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        isFavorite = favorites.contains(product.id),
                        onClick = { onProductClick(product) },
                        onFavorite = { onFavorite(product.id) },
                        onAddToCart = { onAddToCart(product.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
    onAddToCart: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            Image(
                painter = painterResource(id = product.imageRes),
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(125.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.name,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = product.category,
                color = Color.Gray,
                fontSize = 12.sp
            )

            Text(
                text = "${product.price} ₽",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onFavorite) {
                    Text(if (isFavorite) "❤️" else "♡")
                }

                TextButton(onClick = onAddToCart) {
                    Text("В корзину")
                }
            }
        }
    }
}

@Composable
fun ProductDetailsScreen(
    product: Product,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onFavorite: () -> Unit,
    onAddToCart: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Назад")
        }

        Image(
            painter = painterResource(id = product.imageRes),
            contentDescription = product.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = product.name,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = product.category,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = product.description,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "${product.price} ₽",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onAddToCart,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Добавить в корзину")
        }

        OutlinedButton(
            onClick = onFavorite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (isFavorite) {
                    "Удалить из избранного"
                } else {
                    "Добавить в избранное"
                }
            )
        }
    }
}

@Composable
fun FavoritesScreen(
    modifier: Modifier = Modifier,
    favorites: List<Int>,
    onFavorite: (Int) -> Unit,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Int) -> Unit
) {
    val favoriteProducts = products.filter {
        favorites.contains(it.id)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Избранное",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (favoriteProducts.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("В избранном пока ничего нет")
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favoriteProducts, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        isFavorite = true,
                        onClick = { onProductClick(product) },
                        onFavorite = { onFavorite(product.id) },
                        onAddToCart = { onAddToCart(product.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun CartScreen(
    modifier: Modifier = Modifier,
    cart: SnapshotStateMap<Int, Int>,
    onChangeQuantity: (Int, Int) -> Unit,
    onCheckout: () -> Unit
) {
    val cartProducts = products.filter {
        cart.containsKey(it.id)
    }

    val totalPrice = cartProducts.sumOf { product ->
        product.price * (cart[product.id] ?: 0)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Корзина",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (cartProducts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Корзина пуста",
                    fontSize = 18.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartProducts, key = { it.id }) { product ->
                    CartItem(
                        product = product,
                        quantity = cart[product.id] ?: 0,
                        onIncrease = {
                            onChangeQuantity(product.id, 1)
                        },
                        onDecrease = {
                            onChangeQuantity(product.id, -1)
                        },
                        onRemove = {
                            onChangeQuantity(product.id, -(cart[product.id] ?: 0))
                        }
                    )
                }
            }

            HorizontalDivider()

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Итого: $totalPrice ₽",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onCheckout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Оформить заказ")
            }
        }
    }
}

@Composable
fun CartItem(
    product: Product,
    quantity: Int,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = product.imageRes),
                contentDescription = product.name,
                modifier = Modifier.size(85.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.Bold
                )

                Text("${product.price} ₽ за шт.")

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDecrease) {
                        Text("−")
                    }

                    Text(
                        text = quantity.toString(),
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(onClick = onIncrease) {
                        Text("+")
                    }
                }

                TextButton(onClick = onRemove) {
                    Text(
                        "Удалить",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Text(
                text = "${product.price * quantity} ₽",
                fontWeight = FontWeight.Bold
            )
        }
    }
}
