with open("app/src/main/java/com/example/MainActivity.kt", "r") as f:
    content = f.read()

# Fix Screen
old_screen = """sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector) {
  object Home : Screen("home", "Home", Icons.Outlined.Home, Icons.Filled.Home)
  object Category : Screen("category", "Category", Icons.Outlined.Search, Icons.Filled.Search) // Using Search for category exploration
  object Cart : Screen("cart", "Cart", Icons.Outlined.ShoppingCart, Icons.Filled.ShoppingCart)
  object Orders : Screen("orders", "Orders", Icons.Outlined.List, Icons.Filled.List)
  object Profile : Screen("profile", "Profile", Icons.Outlined.Person, Icons.Filled.Person)
}"""

new_screen = """sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector) {
  object Home : Screen("home", "Home", Icons.Outlined.Home, Icons.Filled.Home)
  object Category : Screen("category", "Category", Icons.Outlined.Search, Icons.Filled.Search)
  object Cart : Screen("cart", "Cart", Icons.Outlined.ShoppingCart, Icons.Filled.ShoppingCart)
  object Orders : Screen("orders", "Orders", Icons.Outlined.List, Icons.Filled.List)
  object Profile : Screen("profile", "Profile", Icons.Outlined.Person, Icons.Filled.Person)
  object Search : Screen("search", "Search", Icons.Outlined.Search, Icons.Filled.Search)
  object CameraSearch : Screen("camera", "Camera", Icons.Outlined.CameraAlt, Icons.Filled.CameraAlt)
  object CircleDeals : Screen("circle_deals", "Circle Deals", Icons.Outlined.LocalOffer, Icons.Filled.LocalOffer)
}"""

content = content.replace(old_screen, new_screen)

if "import androidx.compose.animation.core.animateFloat" not in content:
    content = content.replace("import androidx.compose.animation.core.tween", "import androidx.compose.animation.core.tween\nimport androidx.compose.animation.core.animateFloat")

with open("app/src/main/java/com/example/MainActivity.kt", "w") as f:
    f.write(content)
