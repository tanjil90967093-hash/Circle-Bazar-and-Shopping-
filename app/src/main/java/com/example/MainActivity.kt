package com.example

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        MainScreen()
      }
    }
  }
}

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector) {
  object Home : Screen("home", "Home", Icons.Outlined.Home, Icons.Filled.Home)
  object Category : Screen("category", "Category", Icons.Outlined.Search, Icons.Filled.Search)
  object Cart : Screen("cart", "Cart", Icons.Outlined.ShoppingCart, Icons.Filled.ShoppingCart)
  object Orders : Screen("orders", "Orders", Icons.Outlined.List, Icons.Filled.List)
  object Profile : Screen("profile", "Profile", Icons.Outlined.Person, Icons.Filled.Person)
  object Search : Screen("search", "Search", Icons.Outlined.Search, Icons.Filled.Search)
  object CameraSearch : Screen("camera", "Camera", Icons.Outlined.CameraAlt, Icons.Filled.CameraAlt)
  object CircleDeals : Screen("circle_deals", "Circle Deals", Icons.Outlined.LocalOffer, Icons.Filled.LocalOffer)
}

@Composable
fun MainScreen() {
  val navController = rememberNavController()
  val items = listOf(
    Screen.Home,
    Screen.Category,
    Screen.Cart,
    Screen.Orders,
    Screen.Profile
  )

  Scaffold(
    bottomBar = {
      NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
      ) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        items.forEach { screen ->
          NavigationBarItem(
            icon = {
              Icon(
                imageVector = if (currentDestination?.hierarchy?.any { it.route == screen.route } == true) screen.selectedIcon else screen.icon,
                contentDescription = screen.title
              )
            },
            label = { Text(screen.title, fontSize = 10.sp) },
            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
            onClick = {
              navController.navigate(screen.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                  saveState = true
                }
                launchSingleTop = true
                restoreState = true
              }
            },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
              selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer,
              indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
          )
        }
      }
    }
  ) { innerPadding ->
    NavHost(
      navController = navController,
      startDestination = Screen.Home.route,
      modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
    ) {
      composable(Screen.Home.route) { HomeScreen(onSearchClick = { navController.navigate(Screen.Search.route) }, onCameraClick = { navController.navigate(Screen.CameraSearch.route) }, onCircleDealsClick = { navController.navigate(Screen.CircleDeals.route) }) }
      composable(Screen.Category.route) { CategoryScreen() }
      composable(Screen.Cart.route) { CartScreen() }
      composable(Screen.Orders.route) { OrdersScreen() }
      composable(Screen.Profile.route) { ProfileScreen() }
      composable(Screen.Search.route) { SearchScreen(onBack = { navController.popBackStack() }) }
      composable(Screen.CameraSearch.route) { CameraSearchScreen(onBack = { navController.popBackStack() }) }
      composable(Screen.CircleDeals.route) { FullCircleDealsScreen(onBack = { navController.popBackStack() }) }
    }
  }
}

// Data Models
data class Product(
  val id: Int,
  val title: String,
  val imageUrl: String,
  val price: Double,
  val oldPrice: Double? = null,
  val rating: Double,
  val soldCount: Int,
  val discount: Int? = null,
  val stock: Int = 20,
  val maxStock: Int = 100
)

val mockProducts = listOf(
  Product(1, "Haylou LS02 Smart Watch", "https://images.unsplash.com/photo-1546868871-7041f2a55e12?w=500&q=80", 1499.0, 1999.0, 4.5, 1200, 25, 45, 100),
  Product(2, "Lenovo LP40 Pro Earbuds", "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=500&q=80", 899.0, 1299.0, 4.4, 800, 30, 80, 200),
  Product(3, "Arctic Hunter Backpack", "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=500&q=80", 1760.0, 2200.0, 4.6, 600, 20, 15, 50),
  Product(4, "Mini Rechargeable Fan", "https://images.unsplash.com/photo-1618365908648-713d016335a0?w=500&q=80", 595.0, 699.0, 4.3, 500, 15, 5, 20)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onSearchClick: () -> Unit = {}, onCameraClick: () -> Unit = {}, onCircleDealsClick: () -> Unit = {}) {
  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    // 1. Sticky Header
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF2E7D32), Color(0xFF388E3C))))
        .statusBarsPadding()
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Location
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.LocationOn, contentDescription = "Location", tint = Color.White, modifier = Modifier.size(20.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Column {
            Text("Deliver to", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
            Text("Dhaka, Bangladesh", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
          }
          Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = Color.White)
        }
        // Icons
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
          Icon(Icons.Outlined.Search, contentDescription = "Search", tint = Color.White, modifier = Modifier.clickable { /* TODO */ })
          Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", tint = Color.White)
        }
      }
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
      item {
        Box(modifier = Modifier.fillMaxWidth()) {
          // Green background for the top to blend with header
          Box(modifier = Modifier.fillMaxWidth().height(80.dp).background(androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF2E7D32), Color(0xFF388E3C)))))
          
          Column {
             // Banner (behind the search bar slightly)
             Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                AsyncImage(
                  model = "https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=800&q=80",
                  contentDescription = "Banner",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(16.dp))
                )
                
                // Search bar on top of the banner
                Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 12.dp)) {
                  Box(modifier = Modifier.clickable { onSearchClick() }) {
                    TextField(
                      value = "",
                      onValueChange = {},
                      modifier = Modifier.fillMaxWidth().height(44.dp),
                      placeholder = { Text("Search products, brands and stores", color = Color.Gray, fontSize = 12.sp) },
                      leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp)) },
                      trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                          Icon(Icons.Outlined.Mic, contentDescription = "Voice Search", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 4.dp).size(20.dp))
                          Icon(Icons.Outlined.CameraAlt, contentDescription = "Image Search", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(end = 12.dp, start = 4.dp).size(20.dp).clickable { onCameraClick() })
                        }
                      },
                      shape = RoundedCornerShape(22.dp),
                      colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White.copy(alpha = 0.95f),
                        focusedContainerColor = Color.White,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent
                      ),
                      singleLine = true,
                      readOnly = true,
                      enabled = false
                    )
                    // Overlay to handle clicks
                    Box(modifier = Modifier.matchParentSize().clickable { onSearchClick() })
                  }
                }
             }
          }
        }
      }

      item {
        // Circle Deals
        Row(
           modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
           horizontalArrangement = Arrangement.SpaceBetween,
           verticalAlignment = Alignment.CenterVertically
        ) {
           Row(verticalAlignment = Alignment.CenterVertically) {
             Text("Circle Deals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.Black)
             Spacer(modifier = Modifier.width(8.dp))
             // Countdown Timer
             Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                 Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFE53935)).padding(horizontal = 4.dp, vertical = 2.dp)) {
                     Text("02", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                 }
                 Text(":", color = Color(0xFFE53935), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                 Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFE53935)).padding(horizontal = 4.dp, vertical = 2.dp)) {
                     Text("45", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                 }
                 Text(":", color = Color(0xFFE53935), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                 Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFE53935)).padding(horizontal = 4.dp, vertical = 2.dp)) {
                     Text("12", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                 }
             }
           }
           Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onCircleDealsClick() }) {
               Text("See All", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
               Icon(Icons.Outlined.ChevronRight, contentDescription = "See All Deals", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
           }
        }
        Spacer(modifier = Modifier.height(12.dp))
        
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
           items(mockProducts) { product ->
               CircleDealCard(product)
           }
        }
        Spacer(modifier = Modifier.height(24.dp))
      }
      
      item {
        SectionTitle("Categories", "See All")
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          val categories = listOf("Electronics", "Fashion", "Home", "Beauty", "Sports")
          val icons = listOf(Icons.Outlined.Phone, Icons.Outlined.Checkroom, Icons.Outlined.Chair, Icons.Outlined.Face, Icons.Outlined.SportsBasketball)
          items(categories.size) { index ->
            CategoryItem(categories[index], icons[index])
          }
        }
        Spacer(modifier = Modifier.height(16.dp))
      }

      item {
        SectionTitle("Just For You", "")
      }

      // Products Grid
      val chunkedProducts = mockProducts.chunked(2)
      items(chunkedProducts) { rowProducts ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          for (product in rowProducts) {
            ProductCard(product, modifier = Modifier.weight(1f))
          }
          if (rowProducts.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
      
      item { Spacer(modifier = Modifier.height(32.dp)) }
    }
  }
}

@Composable
fun SectionTitle(title: String, action: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    if (action.isNotEmpty()) {
      Text(action, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
    }
  }
}

@Composable
fun CategoryItem(name: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Box(
      modifier = Modifier
        .size(64.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surface)
        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
        .clickable { },
      contentAlignment = Alignment.Center
    ) {
      Box(modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.secondaryContainer), contentAlignment = Alignment.Center) {
          Icon(icon, contentDescription = name, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(20.dp))
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
  }
}

@Composable
fun ProductCard(product: Product, modifier: Modifier = Modifier) {
  Card(
    modifier = modifier.clickable { },
    colors = CardDefaults.cardColors(containerColor = Color.White),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
    shape = RoundedCornerShape(12.dp)
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Box(modifier = Modifier.fillMaxWidth().height(140.dp)) {
        AsyncImage(
          model = product.imageUrl,
          contentDescription = product.title,
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize().padding(12.dp)
        )
        if (product.discount != null) {
          Box(
            modifier = Modifier
              .align(Alignment.TopStart)
              .clip(RoundedCornerShape(4.dp))
              .background(MaterialTheme.colorScheme.primary)
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Text("-${product.discount}%", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
          }
        }
        Icon(
          Icons.Outlined.FavoriteBorder,
          contentDescription = "Favorite",
          tint = Color.DarkGray,
          modifier = Modifier.align(Alignment.TopEnd).size(20.dp).clickable { }
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        product.title,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        color = Color.Black
      )
      Spacer(modifier = Modifier.height(4.dp))
      Row(verticalAlignment = Alignment.Bottom) {
        Text(
          "৳ ${product.price.toInt()}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary
        )
        if (product.oldPrice != null) {
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            "৳ ${product.oldPrice.toInt()}",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            textDecoration = TextDecoration.LineThrough
          )
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.Star, contentDescription = "Rating", tint = Color(0xFFFFB300), modifier = Modifier.size(12.dp))
          Spacer(modifier = Modifier.width(2.dp))
          Text("${product.rating}", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Medium)
          Spacer(modifier = Modifier.width(2.dp))
          Text("(${product.soldCount})", fontSize = 10.sp, color = Color.Gray)
          Spacer(modifier = Modifier.width(4.dp))
          Text("|", fontSize = 10.sp, color = Color.LightGray)
          Spacer(modifier = Modifier.width(4.dp))
          Text("Sold ${if(product.soldCount >= 1000) "${product.soldCount/1000.0}k+".replace(".0k+", "k+") else "${product.soldCount}+"}", fontSize = 10.sp, color = Color.Gray)
        }
        Box(
          modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.primary)
            .clickable { },
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Outlined.ShoppingCart, contentDescription = "Add to Cart", tint = Color.White, modifier = Modifier.size(16.dp))
        }
      }
    }
  }
}

@Composable
fun ProfileScreen() {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.primary)
          .statusBarsPadding()
          .padding(24.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(72.dp)
              .clip(CircleShape)
              .background(Color.White),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(40.dp), tint = Color.LightGray)
          }
          Spacer(modifier = Modifier.width(16.dp))
          Column {
            Text("John Doe", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("john.doe@example.com", color = Color.White.copy(alpha = 0.8f))
          }
        }
      }
    }
    
    val menuItems = listOf(
      "Orders" to Icons.Outlined.List,
      "Wishlist" to Icons.Outlined.FavoriteBorder,
      "Coupons" to Icons.Outlined.ConfirmationNumber,
      "Wallet" to Icons.Outlined.AccountBalanceWallet,
      "Addresses" to Icons.Outlined.LocationOn,
      "Settings" to Icons.Outlined.Settings,
      "Help" to Icons.Outlined.HelpOutline
    )
    
    items(menuItems) { (title, icon) ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { }
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = Color.Gray)
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
    }
    
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { }
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(Icons.Outlined.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.width(16.dp))
        Text("Logout", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen() {
  LazyColumn(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    item {
      TopAppBar(
        title = { Text("Categories", fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
      )
    }
    
    val categoriesList = listOf("Electronics", "Fashion & Apparel", "Home & Kitchen", "Beauty & Health", "Sports & Outdoors", "Automotive", "Toys & Games", "Books & Stationery")
    val iconsList = listOf(Icons.Outlined.Phone, Icons.Outlined.Checkroom, Icons.Outlined.Chair, Icons.Outlined.Face, Icons.Outlined.SportsBasketball, Icons.Outlined.DirectionsCar, Icons.Outlined.Toys, Icons.Outlined.Book)
    
    items(categoriesList.size) { index ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { }
          .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(iconsList[index], contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(categoriesList[index], style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = Color.Gray)
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen() {
  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { Text("My Cart", fontWeight = FontWeight.Bold) },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
    )
    
    if (mockProducts.isEmpty()) {
      Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(Icons.Outlined.ShoppingCart, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
          Spacer(modifier = Modifier.height(16.dp))
          Text("Your cart is empty", color = Color.Gray, style = MaterialTheme.typography.titleMedium)
        }
      }
    } else {
      LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
        items(mockProducts.take(2)) { product ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 8.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.surface)
              .padding(8.dp)
          ) {
            AsyncImage(
              model = product.imageUrl,
              contentDescription = null,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(product.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
              Spacer(modifier = Modifier.height(4.dp))
              Text("$${product.price}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Column(horizontalAlignment = Alignment.End) {
              Icon(Icons.Outlined.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error, modifier = Modifier.clickable {  })
              Spacer(modifier = Modifier.height(12.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant).clickable { }, contentAlignment = Alignment.Center) {
                  Text("-", fontWeight = FontWeight.Bold)
                }
                Text(" 1 ", modifier = Modifier.padding(horizontal = 8.dp))
                Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary).clickable { }, contentAlignment = Alignment.Center) {
                  Text("+", color = Color.White, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      }
      
      // Checkout section
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surface)
          .padding(16.dp)
      ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Subtotal", color = Color.Gray)
          Text("$528.99", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Delivery", color = Color.Gray)
          Text("$10.00", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          Text("Total", style = MaterialTheme.typography.titleMedium)
          Text("$538.99", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
          onClick = { },
          modifier = Modifier.fillMaxWidth().height(50.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
          Text("Checkout", fontSize = 16.sp)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen() {
  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { Text("My Orders", fontWeight = FontWeight.Bold) },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
    )
    
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
      items(3) { index ->
        Card(
          modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Order #CB${10045 + index}", fontWeight = FontWeight.Bold)
              Text(
                if (index == 0) "Processing" else "Delivered",
                color = if (index == 0) MaterialTheme.colorScheme.primary else Color.Gray,
                style = MaterialTheme.typography.bodySmall
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Date: ${20 - index} Jul, 2026", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text("Total Amount: $${125.00 * (index + 1)}", fontWeight = FontWeight.Medium)
              OutlinedButton(onClick = { }, modifier = Modifier.height(36.dp)) {
                Text("Track")
              }
            }
          }
        }
      }
    }
  }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(onBack: () -> Unit) {
  var query by remember { mutableStateOf("") }
  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { 
        TextField(
          value = query,
          onValueChange = { query = it },
          placeholder = { Text("Search products...") },
          colors = TextFieldDefaults.colors(
             unfocusedContainerColor = Color.Transparent,
             focusedContainerColor = Color.Transparent,
             unfocusedIndicatorColor = Color.Transparent,
             focusedIndicatorColor = Color.Transparent
          ),
          modifier = Modifier.fillMaxWidth()
        )
      },
      navigationIcon = {
        IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") }
      },
      actions = {
        IconButton(onClick = { /* Voice Search */ }) { Icon(Icons.Outlined.Mic, contentDescription = "Voice") }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
    )
    
    // Voice Search Hint
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
       Column(horizontalAlignment = Alignment.CenterHorizontally) {
           Icon(Icons.Outlined.Mic, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
           Spacer(modifier = Modifier.height(16.dp))
           Text("Try saying \"Smart Watches\"", color = Color.Gray)
       }
    }
  }
}

@Composable
fun CameraSearchScreen(onBack: () -> Unit) {
  Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
    // Fake Camera Viewfinder
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
       Box(modifier = Modifier.size(250.dp).border(2.dp, Color.White.copy(alpha=0.5f), RoundedCornerShape(16.dp)))
    }
    
    // Top Bar
    Row(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
      IconButton(onClick = onBack) { Icon(Icons.Outlined.Close, contentDescription = "Close", tint = Color.White) }
      IconButton(onClick = { }) { Icon(Icons.Outlined.MoreVert, contentDescription = "More", tint = Color.White) }
    }
    
    // Bottom Gallery Strip
    Column(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 32.dp)) {
      Text("Search with an image", color = Color.White, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 16.dp))
      LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(5) {
          Box(modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)).background(Color.DarkGray))
        }
      }
      Spacer(modifier = Modifier.height(32.dp))
      // Capture Button
      Box(modifier = Modifier.size(72.dp).clip(CircleShape).border(4.dp, Color.White, CircleShape).align(Alignment.CenterHorizontally).clickable{ /* Capture */ }) {
         Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(Color.White).align(Alignment.Center))
      }
    }
  }
}

@Composable
fun CircleDealCard(product: Product, modifier: Modifier = Modifier) {
  Card(
    modifier = modifier.width(160.dp).clickable { },
    colors = CardDefaults.cardColors(containerColor = Color.White),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    shape = RoundedCornerShape(12.dp)
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Box(modifier = Modifier.fillMaxWidth().height(140.dp)) {
        AsyncImage(
          model = product.imageUrl,
          contentDescription = product.title,
          contentScale = ContentScale.Fit,
          modifier = Modifier.fillMaxSize().padding(8.dp)
        )
        if (product.discount != null) {
          Box(
            modifier = Modifier
              .align(Alignment.TopStart)
              .clip(RoundedCornerShape(4.dp))
              .background(Color(0xFFE53935))
              .padding(horizontal = 6.dp, vertical = 2.dp)
          ) {
            Text("-${product.discount}%", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        product.title,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        color = Color.Black
      )
      Spacer(modifier = Modifier.height(4.dp))
      
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Star, contentDescription = "Rating", tint = Color(0xFFFFB300), modifier = Modifier.size(12.dp))
        Spacer(modifier = Modifier.width(2.dp))
        Text("${product.rating}", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.width(4.dp))
        Text("|", fontSize = 10.sp, color = Color.LightGray)
        Spacer(modifier = Modifier.width(4.dp))
        Text("Sold ${if(product.soldCount >= 1000) "${product.soldCount/1000.0}k+".replace(".0k+", "k+") else "${product.soldCount}+"}", fontSize = 10.sp, color = Color.Gray)
      }
      Spacer(modifier = Modifier.height(6.dp))
      
      Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth()) {
        Text(
          "৳ ${product.price.toInt()}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = Color(0xFFE53935)
        )
        if (product.oldPrice != null) {
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            "৳ ${product.oldPrice.toInt()}",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            textDecoration = TextDecoration.LineThrough,
            fontSize = 10.sp
          )
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      
      // Stock Progress Bar
      val sold = product.maxStock - product.stock
      val progress = sold.toFloat() / product.maxStock.toFloat()
      val isLastItem = product.stock == 1
      
      Column(modifier = Modifier.fillMaxWidth()) {
         Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color.LightGray)) {
            // Normal green, but red/orange at the end if it's the last item
            val barBrush = if (isLastItem) {
                androidx.compose.ui.graphics.Brush.horizontalGradient(
                    0.0f to Color(0xFF388E3C),
                    0.7f to Color(0xFF388E3C),
                    1.0f to Color(0xFFFF5722)
                )
            } else {
                androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF388E3C), Color(0xFF388E3C)))
            }
            
            Box(modifier = Modifier.fillMaxWidth(progress).height(6.dp).clip(RoundedCornerShape(3.dp)).background(barBrush))
            
            if (isLastItem && progress > 0f) {
                // Fire animation
                val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition()
                val alpha by infiniteTransition.animateFloat(
                    initialValue = 0.5f,
                    targetValue = 1f,
                    animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                        animation = androidx.compose.animation.core.tween(500),
                        repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                    ),
                    label = "fireAlpha" 
                )
                Icon(
                    Icons.Filled.LocalFireDepartment,
                    contentDescription = "Hot",
                    tint = Color(0xFFFF5722).copy(alpha = alpha),
                    modifier = Modifier.align(Alignment.CenterStart).offset(x = 136.dp * progress - 8.dp).size(12.dp) // Approximate offset based on card width (160 - 24 padding = 136 width)
                )
            }
         }
         Spacer(modifier = Modifier.height(4.dp))
         Text(if (isLastItem) "Only 1 Left" else "Only ${product.stock} Left", fontSize = 10.sp, color = if (isLastItem) Color(0xFFFF5722) else Color.Gray, fontWeight = if (isLastItem) FontWeight.Bold else FontWeight.Normal)
      }
    }
  }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullCircleDealsScreen(onBack: () -> Unit) {
  val listState = androidx.compose.foundation.lazy.rememberLazyListState()
  
  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { Text("Circle Deals", fontWeight = FontWeight.Bold) },
      navigationIcon = {
        IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") }
      },
      actions = {
        IconButton(onClick = { /* Search */ }) { Icon(Icons.Outlined.Search, contentDescription = "Search") }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
    )
    
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
       item {
         // Premium Banner
         AsyncImage(
            model = "https://images.unsplash.com/photo-1607082349566-187342175e2f?w=800&q=80",
            contentDescription = "Flash Sale Banner",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(140.dp)
         )
       }
       
       item {
         // Countdown and Filters
         Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(16.dp)) {
           Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
               Text("Ending in", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
               Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                   Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFE53935)).padding(horizontal = 6.dp, vertical = 4.dp)) {
                       Text("02", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                   }
                   Text(":", color = Color(0xFFE53935), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                   Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFE53935)).padding(horizontal = 6.dp, vertical = 4.dp)) {
                       Text("45", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                   }
                   Text(":", color = Color(0xFFE53935), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                   Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFFE53935)).padding(horizontal = 6.dp, vertical = 4.dp)) {
                       Text("12", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                   }
               }
           }
           Spacer(modifier = Modifier.height(16.dp))
           LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
               val filters = listOf("All", "Electronics", "Fashion", "Home", "Beauty")
               items(filters.size) { index ->
                   val isSelected = index == 0
                   Box(
                       modifier = Modifier
                         .clip(RoundedCornerShape(16.dp))
                         .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.3f))
                         .padding(horizontal = 16.dp, vertical = 8.dp)
                         .clickable { }
                   ) {
                       Text(filters[index], color = if (isSelected) Color.White else Color.Black, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal)
                   }
               }
           }
         }
       }
       
       item { Spacer(modifier = Modifier.height(8.dp)) }
       
       // Product Grid
       val chunkedProducts = (mockProducts + mockProducts + mockProducts).chunked(2)
       items(chunkedProducts.size) { index ->
          val rowProducts = chunkedProducts[index]
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            for (product in rowProducts) {
               CircleDealCard(product, modifier = Modifier.weight(1f))
            }
            if (rowProducts.size == 1) {
               Spacer(modifier = Modifier.weight(1f))
            }
          }
       }
       
       item { Spacer(modifier = Modifier.height(32.dp)) }
    }
  }
}
