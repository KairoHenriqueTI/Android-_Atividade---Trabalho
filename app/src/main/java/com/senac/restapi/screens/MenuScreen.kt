package com.senac.restapi.screens

import android.app.Activity
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil3.compose.AsyncImage
import com.senac.restapi.database.TripEntity
import com.senac.restapi.ui.theme.*
import com.senac.restapi.viewmodel.DestinationViewModel
import com.senac.restapi.viewmodel.LocationState
import com.senac.restapi.viewmodel.LocationViewModel
import com.senac.restapi.viewmodel.TripViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MenuItem(val title: String, val icon: ImageVector) {
    HOME("Menu Geral", Icons.Default.Home),
    NEW_TRIP("Nova Viagem", Icons.Default.AddCircle),
    MY_TRIPS("Minhas Viagens", Icons.Default.Luggage),
    ABOUT("Sobre", Icons.Default.Info)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    destinationViewModel: DestinationViewModel,
    tripViewModel: TripViewModel,
    locationViewModel: LocationViewModel,
    userId: Int
) {
    val destinations by destinationViewModel.destinations.collectAsStateWithLifecycle()
    val isLoading by destinationViewModel.loadState.collectAsStateWithLifecycle()
    val locationState by locationViewModel.locationState.collectAsStateWithLifecycle()
    val currentCityTrip by tripViewModel.currentCityTrip.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedMenuItem by remember { mutableStateOf(MenuItem.HOME) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        destinationViewModel.loadDestinations()
    }

    BackHandler {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else if (selectedMenuItem == MenuItem.HOME) {
            (context as? Activity)?.finish()
        } else {
            selectedMenuItem = MenuItem.HOME
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = TravelCardBg
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 16.dp)
                    ) {
                        Text(
                            text = "✈️",
                            fontSize = 32.sp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "TravelApp",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = TravelGreenDark
                        )
                    }

                    HorizontalDivider(color = TravelGreenLight.copy(alpha = 0.4f))

                    Spacer(modifier = Modifier.height(16.dp))

                    listOf(MenuItem.HOME, MenuItem.NEW_TRIP, MenuItem.MY_TRIPS).forEach { menuItem ->
                        NavigationDrawerItem(
                            icon = {
                                Icon(
                                    imageVector = menuItem.icon,
                                    contentDescription = menuItem.title,
                                    tint = if (selectedMenuItem == menuItem) TravelGreen else TravelGray
                                )
                            },
                            label = {
                                Text(
                                    text = menuItem.title,
                                    fontWeight = if (selectedMenuItem == menuItem) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            selected = selectedMenuItem == menuItem,
                            onClick = {
                                selectedMenuItem = menuItem
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = TravelGreen.copy(alpha = 0.2f),
                                selectedIconColor = TravelGreen,
                                selectedTextColor = TravelGreenDark,
                                unselectedIconColor = TravelGray,
                                unselectedTextColor = TravelGray
                            ),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = TravelGreenLight.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(12.dp))

                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = MenuItem.ABOUT.icon,
                                contentDescription = MenuItem.ABOUT.title,
                                tint = if (selectedMenuItem == MenuItem.ABOUT) TravelGreen else TravelGray
                            )
                        },
                        label = {
                            Text(
                                text = MenuItem.ABOUT.title,
                                fontWeight = if (selectedMenuItem == MenuItem.ABOUT) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        selected = selectedMenuItem == MenuItem.ABOUT,
                        onClick = {
                            selectedMenuItem = MenuItem.ABOUT
                            scope.launch { drawerState.close() }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = TravelGreen.copy(alpha = 0.2f),
                            selectedIconColor = TravelGreen,
                            selectedTextColor = TravelGreenDark,
                            unselectedIconColor = TravelGray,
                            unselectedTextColor = TravelGray
                        ),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Flight,
                                contentDescription = null,
                                tint = TravelOnPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                selectedMenuItem.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu",
                                tint = TravelOnPrimary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = TravelGreen,
                        titleContentColor = TravelOnPrimary
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TravelBackground)
                    .padding(innerPadding)
            ) {
                when (selectedMenuItem) {
                    MenuItem.HOME -> {
                        HomeContent(
                            destinations = destinations,
                            isLoading = isLoading,
                            locationState = locationState,
                            currentCityTrip = currentCityTrip,
                            onCityLocated = { city ->
                                tripViewModel.setCurrentUserId(userId)
                                tripViewModel.setCurrentCity(city)
                            },
                            onRequestLocation = {
                                locationViewModel.requestUserCity()
                            }
                        )
                    }
                    MenuItem.NEW_TRIP -> {
                        TripsScreen(
                            userId = userId,
                            onCreateTrip = { tripUserId, destino, tipo, dataInicio, dataFim, orcamento ->
                                tripViewModel.setCurrentUserId(tripUserId)
                                tripViewModel.addTrip(
                                    userId = tripUserId,
                                    destino = destino,
                                    tipo = tipo,
                                    dataInicio = dataInicio,
                                    dataFim = dataFim,
                                    orcamento = orcamento
                                )
                                selectedMenuItem = MenuItem.MY_TRIPS
                            }
                        )
                    }
                    MenuItem.MY_TRIPS -> {
                        MyTripsScreen(
                            tripViewModel = tripViewModel,
                            userId = userId
                        )
                    }
                    MenuItem.ABOUT -> {
                        AboutContent()
                    }
                }
            }
        }
    }
}

@Composable
fun AboutContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Sobre",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TravelGreenDark
        )
        Text(
            text = "TravelApp organiza viagens de lazer e negócios com cadastro local, login e armazenamento em Room.",
            fontSize = 16.sp,
            color = TravelGray,
            lineHeight = 22.sp
        )
        Text(
            text = "Projeto desenvolvido com Kotlin, Jetpack Compose, ViewModel, Navigation e Room.",
            fontSize = 14.sp,
            color = TravelOnSurface
        )
    }
}

@Composable
fun HomeContent(
    destinations: List<com.senac.restapi.database.DestinationEntity>,
    isLoading: com.senac.restapi.viewmodel.DestinationLoadState,
    locationState: LocationState,
    currentCityTrip: TripEntity?,
    onCityLocated: (String) -> Unit,
    onRequestLocation: () -> Unit
) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            onRequestLocation()
        }
    }

    LaunchedEffect(Unit) {
        val hasFineLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarseLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasFineLocation || hasCoarseLocation) {
            onRequestLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(locationState) {
        if (locationState is LocationState.Success) {
            onCityLocated(locationState.city)
        }
    }

    when (isLoading) {
        is com.senac.restapi.viewmodel.DestinationLoadState.Loading -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = TravelGreen, strokeWidth = 3.dp)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Buscando destinos...", color = TravelGray, fontSize = 14.sp)
            }
        }
        else -> {
            if (destinations.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("✈️", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Nenhum destino encontrado", color = TravelGray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        CurrentLocationTripCard(
                            locationState = locationState,
                            trip = currentCityTrip,
                            onRequestPermission = {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            },
                            onRequestLocation = onRequestLocation
                        )
                    }

                    item {
                        Text(
                            text = "${destinations.size} destinos disponíveis",
                            fontSize = 13.sp,
                            color = TravelGray,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    items(destinations) { destination ->
                        DestinationCard(destination = destination)
                    }
                }
            }
        }
    }
}

@Composable
fun CurrentLocationTripCard(
    locationState: LocationState,
    trip: TripEntity?,
    onRequestPermission: () -> Unit,
    onRequestLocation: () -> Unit
) {
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val currencyFormatter = remember { NumberFormat.getCurrencyInstance(Locale("pt", "BR")) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TravelCardBg),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Viagem atual pela sua localização",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TravelGreenDark
            )

            when (locationState) {
                LocationState.Idle,
                LocationState.Loading -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = TravelGreen,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buscando sua cidade...", color = TravelGray, fontSize = 14.sp)
                    }
                }

                LocationState.PermissionRequired -> {
                    Text(
                        text = "Permita o acesso à localização para buscar uma viagem na sua cidade.",
                        color = TravelGray,
                        fontSize = 14.sp
                    )
                    Button(
                        onClick = onRequestPermission,
                        colors = ButtonDefaults.buttonColors(containerColor = TravelGreen)
                    ) {
                        Text("Permitir localização")
                    }
                }

                is LocationState.Error -> {
                    Text(
                        text = locationState.message,
                        color = TravelError,
                        fontSize = 14.sp
                    )
                    TextButton(onClick = onRequestLocation) {
                        Text("Tentar novamente", color = TravelGreen)
                    }
                }

                is LocationState.Success -> {
                    Text(
                        text = "Cidade: ${locationState.city}",
                        color = TravelGray,
                        fontSize = 14.sp
                    )

                    if (trip == null) {
                        Text(
                            text = "Nenhuma viagem ativa encontrada para esta cidade hoje.",
                            color = TravelGray,
                            fontSize = 14.sp
                        )
                    } else {
                        Text("Destino: ${trip.destino}", color = TravelOnSurface, fontSize = 14.sp)
                        Text("Data início: ${dateFormatter.format(Date(trip.dataInicio))}", color = TravelOnSurface, fontSize = 14.sp)
                        Text("Data final: ${dateFormatter.format(Date(trip.dataFim))}", color = TravelOnSurface, fontSize = 14.sp)
                        Text("Tipo: ${trip.tipo}", color = TravelOnSurface, fontSize = 14.sp)
                        Text("Orçamento: ${currencyFormatter.format(trip.orcamento)}", color = TravelOnSurface, fontSize = 14.sp)
                        Text("Total de gastos: ${currencyFormatter.format(0)}", color = TravelOnSurface, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun DestinationCard(destination: com.senac.restapi.database.DestinationEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TravelCardBg),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = destination.imageUrl,
                contentDescription = destination.title,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = destination.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TravelGreenDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = TravelGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = destination.rating.toString(),
                        fontSize = 14.sp,
                        color = TravelGray
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "R$ ${String.format("%.2f", destination.price)}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TravelGreen
                )
            }
        }
    }
}
