package com.example.miammiam7

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import com.example.miammiam7.viewmodel.*
import com.example.miammiam7.data.ItemEntity

data class Ingredient(val name: String, val qty: Double, val unit: String)
data class Recipe(val title: String, val minutes: Int, val serves: Int,
                  val seasonTags: List<String>, val mealTags: List<String>, val ingredients: List<Ingredient>)

suspend fun loadRecipes(context: Context): List<Recipe> = withContext(Dispatchers.IO) {
  val text = context.assets.open("recipes.json").bufferedReader().use { it.readText() }
  val arr = JSONArray(text)
  (0 until arr.length()).map { i ->
    val o = arr.getJSONObject(i)
    val ingredients = o.getJSONArray("ingredients")
    val list = (0 until ingredients.length()).map { j ->
      val ing = ingredients.getJSONObject(j)
      Ingredient(ing.getString("name"), ing.getDouble("qty"), ing.getString("unit"))
    }
    Recipe(
      title = o.getString("title"),
      minutes = o.getInt("minutes"),
      serves = o.getInt("serves"),
      seasonTags = o.getJSONArray("seasonTags").let { a -> (0 until a.length()).map { a.getString(it) } },
      mealTags = o.getJSONArray("mealTags").let { a -> (0 until a.length()).map { a.getString(it) } },
      ingredients = list
    )
  }
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContent { App() }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
  val nav = rememberNavController()
  var lastScan by remember { mutableStateOf<String?>(null) }
  MaterialTheme {
    Scaffold(topBar = { TopAppBar(title = { Text("Miam-Miam 7") }) }) { pad ->
      NavHost(navController = nav, startDestination = "home", modifier = Modifier.padding(pad)) {
        composable("home") { HomeScreen(nav, lastScan) }
        composable("inventory") { InventoryScreen(nav) }
        composable("shopping") { ShoppingScreen(nav) }
        composable("suggestions") { SuggestionsScreen(nav) }
        composable("scan") {
          val shopVm: ShoppingViewModel = hiltViewModel()
          ScanScreen(
            onClose = { nav.popBackStack() },
            onBarcode = { value -> lastScan = value },
            onAddToShopping = { code ->
              val bvm: BarcodeViewModel = hiltViewModel()
              val scope = rememberCoroutineScope()
              scope.launch {
                val map = bvm.get(code)
                if (map != null) {
                  shopVm.add(map.name, map.unit, map.defaultQty, barcode = code)
                } else {
                  shopVm.add(name = "Produit $code", unit = "piece", qty = 1.0, barcode = code)
                }
              }
            },
            onMapBarcode = { code -> nav.navigate("barcodeMap/$code") }
          )
        }
        composable("barcodeMap/{code}") { backStackEntry ->
          val code = backStackEntry.arguments?.getString("code") ?: ""
          BarcodeMapScreen(code = code, onBack = { nav.popBackStack() })
        }
      }
    }
  }
}

@Composable
fun HomeScreen(nav: NavHostController, lastScan: String?) {
  Column(Modifier.padding(16.dp)) {
    Text("Stock + Recettes + Scan + Liste d’achats + Cuisiner + Mapping code-barres ✅", style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(12.dp))
    Row {
      Button(onClick = { nav.navigate("inventory") }) { Text("Stock") }
      Spacer(Modifier.width(8.dp))
      Button(onClick = { nav.navigate("suggestions") }) { Text("Recettes") }
      Spacer(Modifier.width(8.dp))
      Button(onClick = { nav.navigate("shopping") }) { Text("Achats") }
      Spacer(Modifier.width(8.dp))
      Button(onClick = { nav.navigate("scan") }) { Text("Scanner") }
    }
    Spacer(Modifier.height(12.dp))
    if (lastScan != null) Text("Dernier code scanné: $lastScan")
  }
}

@Composable
fun InventoryScreen(nav: NavHostController, vm: InventoryViewModel = hiltViewModel()) {
  val items by vm.items.collectAsState(emptyList())
  var name by remember { mutableStateOf("") }
  var unit by remember { mutableStateOf("g") }
  var qty by remember { mutableStateOf("100") }
  var location by remember { mutableStateOf("FRIDGE") }
  val scope = rememberCoroutineScope()

  Column(Modifier.fillMaxSize().padding(16.dp)) {
    Row { OutlinedButton(onClick = { nav.popBackStack() }) { Text("← Accueil") } }
    Spacer(Modifier.height(8.dp))

    Text("Ajouter un article")
    Spacer(Modifier.height(6.dp))
    Row(Modifier.fillMaxWidth()) {
      OutlinedTextField(name, { name = it }, label = { Text("Nom") }, modifier = Modifier.weight(1f))
      Spacer(Modifier.width(6.dp))
      OutlinedTextField(qty, { qty = it }, label = { Text("Qté") }, modifier = Modifier.width(100.dp))
      Spacer(Modifier.width(6.dp))
      OutlinedTextField(unit, { unit = it }, label = { Text("Unité") }, modifier = Modifier.width(100.dp))
    }
    Spacer(Modifier.height(6.dp))
    Row {
      FilterChip(selected = location=="FRIDGE", onClick = { location="FRIDGE" }, label = { Text("Frigo") })
      Spacer(Modifier.width(6.dp))
      FilterChip(selected = location=="FREEZER", onClick = { location="FREEZER" }, label = { Text("Congélo") })
      Spacer(Modifier.width(6.dp))
      FilterChip(selected = location=="PANTRY", onClick = { location="PANTRY" }, label = { Text("Placard") })
    }
    Spacer(Modifier.height(6.dp))
    Button(onClick = {
      val q = qty.toDoubleOrNull() ?: 1.0
      if (name.isNotBlank()) scope.launch { vm.add(name, unit.ifBlank { "g" }, q, location) }
      name = ""; qty = "100"
    }) { Text("Ajouter") }

    Spacer(Modifier.height(12.dp))
    Text("Stock actuel", style = MaterialTheme.typography.titleMedium)
    LazyColumn {
      items(items) { it ->
        ListItem(
          headlineContent = { Text(it.name) },
          supportingContent = { Text("${it.quantity} ${it.unit} • ${it.location}") }
        )
        Divider()
      }
    }
  }
}

@Composable
fun ShoppingScreen(nav: NavHostController, vm: ShoppingViewModel = hiltViewModel(), invVm: InventoryViewModel = hiltViewModel()) {
  val items by vm.items.collectAsState(emptyList())
  var name by remember { mutableStateOf("") }
  var unit by remember { mutableStateOf("piece") }
  var qty by remember { mutableStateOf("1") }
  val scope = rememberCoroutineScope()

  Column(Modifier.fillMaxSize().padding(16.dp)) {
    Row { OutlinedButton(onClick = { nav.popBackStack() }) { Text("← Accueil") } }
    Spacer(Modifier.height(8.dp))

    Text("Ajouter à la liste d’achats")
    Spacer(Modifier.height(6.dp))
    Row(Modifier.fillMaxWidth()) {
      OutlinedTextField(name, { name = it }, label = { Text("Nom") }, modifier = Modifier.weight(1f))
      Spacer(Modifier.width(6.dp))
      OutlinedTextField(qty, { qty = it }, label = { Text("Qté") }, modifier = Modifier.width(100.dp))
      Spacer(Modifier.width(6.dp))
      OutlinedTextField(unit, { unit = it }, label = { Text("Unité") }, modifier = Modifier.width(100.dp))
    }
    Spacer(Modifier.height(6.dp))
    Button(onClick = {
      val q = qty.toDoubleOrNull() ?: 1.0
      if (name.isNotBlank()) scope.launch { vm.add(name, unit.ifBlank { "piece" }, q) }
      name = ""; qty = "1"
    }) { Text("Ajouter") }

    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      Text("Liste d’achats", style = MaterialTheme.typography.titleMedium)
      Row {
        OutlinedButton(onClick = { scope.launch { vm.deleteChecked() } }) { Text("Supprimer cochés") }
        Spacer(Modifier.width(8.dp))
        Button(onClick = {
          // Transformer les lignes cochées en stock (Frigo par défaut)
          scope.launch {
            items.filter { it.checked }.forEach { line ->
              invVm.add(line.name, line.unit, line.quantity, "FRIDGE")
            }
            vm.deleteChecked()
          }
        }) { Text("Tout acheter → Stock") }
      }
    }
    LazyColumn {
      items(items) { it ->
        ListItem(
          headlineContent = { Text(it.name) },
          supportingContent = { Text("${it.quantity} ${it.unit}" + (it.barcode?.let { b -> " • $b" } ?: "")) },
          trailingContent = {
            val checked = it.checked
            OutlinedButton(onClick = { scope.launch { vm.setChecked(it.id, !checked) } }) {
              Text(if (checked) "☑" else "☐")
            }
          }
        )
        Divider()
      }
    }
  }
}

@Composable
fun SuggestionsScreen(nav: NavHostController, invVm: InventoryViewModel = hiltViewModel(), shopVm: ShoppingViewModel = hiltViewModel()) {
  val ctx = androidx.compose.ui.platform.LocalContext.current
  val stock by invVm.items.collectAsState(emptyList())
  var recipes by remember { mutableStateOf<List<Recipe>>(emptyList()) }
  var people by remember { mutableStateOf(2) }
  var meal by remember { mutableStateOf( "midi") }
  var season by remember { mutableStateOf(currentSeasonTag()) }
  val scope = rememberCoroutineScope()

  LaunchedEffect(Unit) { recipes = loadRecipes(ctx) }

  Column(Modifier.fillMaxSize().padding(16.dp)) {
    Row { OutlinedButton(onClick = { nav.popBackStack() }) { Text("← Accueil") } }
    Spacer(Modifier.height(8.dp))
    Row {
      Text("Personnes: $people"); Spacer(Modifier.width(6.dp))
      Button(onClick = { people = (people-1).coerceAtLeast(1) }) { Text("-") }
      Spacer(Modifier.width(4.dp))
      Button(onClick = { people = (people+1).coerceAtMost(6) }) { Text("+") }
      Spacer(Modifier.width(8.dp))
      FilterChip(selected = meal=="midi", onClick = { meal="midi" }, label = { Text("Midi") })
      Spacer(Modifier.width(6.dp))
      FilterChip(selected = meal=="soir", onClick = { meal="soir" }, label = { Text("Soir") })
      Spacer(Modifier.width(8.dp))
      Text("Saison: $season")
    }
    Spacer(Modifier.height(8.dp))

    val filtered = recipes.filter { it.mealTags.contains(meal) && it.seasonTags.contains(season) }
    LazyColumn {
      items(filtered.map { r ->
        val (cover, _) = coverageWithStock(r, people, stock)
        val deltas = missingWithQuantities(r, people, stock)
        Triple(r, cover, deltas)
      }.sortedByDescending { it.second }) { (r, cover, deltas) ->
        Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
          Column(Modifier.padding(12.dp)) {
            Text(r.title, style = MaterialTheme.typography.titleMedium)
            Text("Prêt en ${r.minutes} min • Couverture ${"%.0f".format(cover*100)}% • Manquants: ${deltas.size}")
            if (deltas.isNotEmpty()) Text("À prévoir: " + deltas.joinToString { "${it.first} (${it.second} ${it.third})" })
            Spacer(Modifier.height(6.dp))
            Row {
              if (deltas.isNotEmpty()) {
                Button(onClick = {
                  deltas.forEach { (name, q, unit) -> shopVm.add(name, unit, q) }
                }) { Text("Ajouter manquants à la liste") }
                Spacer(Modifier.width(8.dp))
              }
              Button(onClick = {
                // “Cuisiner” : décrémente le stock
                scope.launch {
                  r.ingredients.forEach { ing ->
                    val need = ing.qty * people / r.serves.toDouble()
                    invVm.consumeByName(ing.name, need)
                  }
                }
              }) { Text("Cuisiner (décrémente le stock)") }
            }
          }
        }
      }
    }
  }
}

@Composable
fun BarcodeMapScreen(code: String, onBack: () -> Unit, vm: BarcodeViewModel = hiltViewModel()) {
  val mappings by vm.mappings.collectAsState(emptyList())
  var name by remember { mutableStateOf("") }
  var unit by remember { mutableStateOf("piece") }
  var qty by remember { mutableStateOf("1.0") }
  val scope = rememberCoroutineScope()

  LaunchedEffect(code) {
    val existing = vm.get(code)
    if (existing != null) {
      name = existing.name
      unit = existing.unit
      qty = existing.defaultQty.toString()
    }
  }

  Column(Modifier.fillMaxSize().padding(16.dp)) {
    Row { OutlinedButton(onClick = onBack) { Text("← Retour") } }
    Spacer(Modifier.height(8.dp))
    Text("Associer le code $code à un produit")
    Spacer(Modifier.height(8.dp))
    OutlinedTextField(name, { name = it }, label = { Text("Nom du produit") }, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(6.dp))
    Row {
      OutlinedTextField(unit, { unit = it }, label = { Text("Unité") })
      Spacer(Modifier.width(8.dp))
      OutlinedTextField(qty, { qty = it }, label = { Text("Qté par scan") })
    }
    Spacer(Modifier.height(8.dp))
    Button(onClick = {
      val q = qty.toDoubleOrNull() ?: 1.0
      scope.launch { vm.upsert(code, name.ifBlank { "Produit $code" }, unit.ifBlank { "piece" }, q) }
      onBack()
    }) { Text("Enregistrer") }

    Spacer(Modifier.height(16.dp))
    Text("Mappings existants", style = MaterialTheme.typography.titleMedium)
    LazyColumn {
      items(mappings) { m ->
        ListItem(
          headlineContent = { Text("${m.name} • ${m.barcode}") },
          supportingContent = { Text("${m.defaultQty} ${m.unit} / scan") },
          trailingContent = {
            OutlinedButton(onClick = { scope.launch { vm.delete(m.barcode) } }) { Text("Suppr") }
          }
        )
        Divider()
      }
    }
  }
}

fun currentSeasonTag(): String {
  val m = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1
  return when (m) { 12,1,2 -> "hiver"; 3,4,5 -> "printemps"; 6,7,8 -> "été"; else -> "automne" }
}

fun coverageWithStock(r: Recipe, people: Int, stock: List<ItemEntity>): Pair<Double, List<String>> {
  var have = 0
  val missing = mutableListOf<String>()
  for (ing in r.ingredients) {
    val need = ing.qty * people / r.serves.toDouble()
    val onHand = stock.filter { it.name.equals(ing.name, true) }.sumOf { it.quantity }
    if (onHand + 1e-6 >= need) have++ else missing += ing.name
  }
  val cover = if (r.ingredients.isNotEmpty()) have.toDouble() / r.ingredients.size else 0.0
  return cover to missing
}

fun missingWithQuantities(r: Recipe, people: Int, stock: List<ItemEntity>): List<Triple<String, Double, String>> {
  val result = mutableListOf<Triple<String, Double, String>>()
  for (ing in r.ingredients) {
    val need = ing.qty * people / r.serves.toDouble()
    val onHand = stock.filter { it.name.equals(ing.name, true) }.sumOf { it.quantity }
    val delta = (need - onHand).coerceAtLeast(0.0)
    if (delta > 1e-6) result += Triple(ing.name, kotlin.math.ceil(delta * 100.0)/100.0, ing.unit)
  }
  return result
}
