package com.example.practica14

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.example.practica14.data.AppDatabase
import com.example.practica14.data.MarcadorEntity
import kotlinx.coroutines.launch
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@Composable
fun MapaOSMScreen() {
    val context = LocalContext.current
    var permissionGranted by remember { mutableStateOf(false) }

    // Reto Fase 2: base de datos, marcadores guardados y corrutinas para insertar
    val dao = remember { AppDatabase.getDatabase(context).marcadorDao() }
    val marcadores by dao.obtenerTodos().collectAsState(initial = emptyList())
    val coroutineScope = rememberCoroutineScope()

    // Solicitar permiso de GPS
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        permissionGranted = isGranted
    }

    // Verificar el permiso al iniciar la aplicación
    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            permissionGranted = true
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize().systemBarsPadding(), // Evita que el mapa quede debajo de la barra de estado
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.OpenTopo)
                tileProvider.clearTileCache()
                setMultiTouchControls(true)
                controller.setZoom(17.0)
                controller.setCenter(GeoPoint(25.7905, -108.9875))

                // Reto Fase 2.4: al detectar un toque prolongado se guarda la coordenada en Room
                overlays.add(MapEventsOverlay(object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean = false

                    override fun longPressHelper(p: GeoPoint?): Boolean {
                        p ?: return false
                        coroutineScope.launch {
                            dao.insertar(
                                MarcadorEntity(
                                    latitud = p.latitude,
                                    longitud = p.longitude,
                                    titulo = "Punto (%.5f, %.5f)".format(p.latitude, p.longitude)
                                )
                            )
                        }
                        return true
                    }
                }))
            }
        },
        update = { mapView ->
            if (permissionGranted && mapView.overlays.none { it is MyLocationNewOverlay }) {
                val locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(context), mapView)

                // Reto Fase 1: reemplazar el icono blanco por el vector rojo convertido a Bitmap
                val iconoRojo = ContextCompat.getDrawable(context, R.drawable.ic_ubicacion_roja)!!.toBitmap()
                locationOverlay.setPersonIcon(iconoRojo)
                locationOverlay.setDirectionArrow(iconoRojo, iconoRojo)

                locationOverlay.enableMyLocation()
                locationOverlay.enableFollowLocation()

                // Obliga a la cámara a viajar a la ubicación en el primer impacto de señal
                locationOverlay.runOnFirstFix {
                    mapView.post {
                        val currentLocation = locationOverlay.myLocation
                        if (currentLocation != null) {
                            mapView.controller.setZoom(17.0)
                            mapView.controller.setCenter(currentLocation)
                        }
                    }
                }

                mapView.overlays.add(locationOverlay)
                mapView.invalidate()
            }

            // Reto Fase 2.4: dibujamos un Marker por cada punto guardado en Room
            mapView.overlays.removeAll { it is Marker }
            marcadores.forEach { marcador ->
                val marker = Marker(mapView).apply {
                    position = GeoPoint(marcador.latitud, marcador.longitud)
                    title = marcador.titulo
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                mapView.overlays.add(marker)
            }
            mapView.invalidate()
        }
    )
}
