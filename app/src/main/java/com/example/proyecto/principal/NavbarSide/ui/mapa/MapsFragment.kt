package com.example.proyecto.principal.NavbarSide.ui.mapa

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.proyecto.R
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.libraries.places.api.Places
import com.loopj.android.http.AsyncHttpClient
import com.loopj.android.http.JsonHttpResponseHandler
import cz.msebera.android.httpclient.Header
import org.json.JSONException
import org.json.JSONObject
import java.util.Locale

class MapsFragment : Fragment(), OnMapReadyCallback {
    private var mMap: GoogleMap? = null
    private val API_KEY = "AIzaSyCmmPWxATKdEsKWRngB93_yPCp6ZUn4FoE"

    private val zonasLima = arrayOf<LatLng>(
        LatLng(-12.0464, -77.0428),  // Lima Centro
        LatLng(-12.1210, -77.0305),  // Surco
        LatLng(-12.0611, -76.9347),  // La Molina
        LatLng(-11.9392, -77.0651),  // Callao
        LatLng(-12.0860, -76.9750),  // SJM
        LatLng(-12.0500, -77.1000),  // San Miguel
        LatLng(-12.0336, -76.9405),  // Ate
        LatLng(-12.0268, -77.0717),  // Magdalena
        LatLng(-11.9324, -77.0727),  //Comas
        LatLng(-11.9891, -77.0876),  //Independencia
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_maps, container, false)

        if (!Places.isInitialized()) {
            Places.initialize(requireContext(), API_KEY)
        }

        val mapFragment =
            getChildFragmentManager().findFragmentById(R.id.map) as SupportMapFragment?

        if (mapFragment != null) {
            mapFragment.getMapAsync(this)
        }

        return view
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        // Iniciar en Centro de Lima
        val limaCentro = LatLng(-12.0464, -77.0428)
        mMap!!.moveCamera(CameraUpdateFactory.newLatLngZoom(limaCentro, 11f))

        // Buscar restaurantes en cada zona
        for (zona in zonasLima) {
            buscarRestaurantes(zona)
        }
    }

    private fun buscarRestaurantes(ubicacion: LatLng) {
        val url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?" +
                "location=" + ubicacion.latitude + "," + ubicacion.longitude +
                "&radius=2000" +  //
                "&type=restaurant" +
                "&key=" + API_KEY

        val client = AsyncHttpClient()
        client.get(url, object : JsonHttpResponseHandler() {
            override fun onSuccess(
                statusCode: Int,
                headers: Array<Header?>?,
                response: JSONObject
            ) {
                try {
                    val resultados = response.getJSONArray("results")

                    for (i in 0..<resultados.length()) {
                        val lugar = resultados.getJSONObject(i)
                        val location = lugar.getJSONObject("geometry").getJSONObject("location")
                        val lat = location.getDouble("lat")
                        val lng = location.getDouble("lng")
                        val nombre = lugar.getString("name").lowercase(Locale.getDefault())

                        val posicion = LatLng(lat, lng)

                        val esComidaRapida =
                            nombre.contains("kfc") ||
                                    nombre.contains("burger") ||
                                    nombre.contains("pollo") ||
                                    nombre.contains("pizza") ||
                                    nombre.contains("fast") ||
                                    nombre.contains("taco")

                        val markerOptions = MarkerOptions()
                            .position(posicion)
                            .title(nombre)

                        if (esComidaRapida) {
                            markerOptions.icon(
                                BitmapDescriptorFactory.defaultMarker(
                                    BitmapDescriptorFactory.HUE_YELLOW
                                )
                            )
                        } else {
                            markerOptions.icon(
                                BitmapDescriptorFactory.defaultMarker(
                                    BitmapDescriptorFactory.HUE_AZURE
                                )
                            )
                        }

                        mMap!!.addMarker(markerOptions)
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }

            override fun onFailure(
                statusCode: Int,
                headers: Array<Header?>?,
                throwable: Throwable,
                errorResponse: JSONObject?
            ) {
                throwable.printStackTrace()
            }
        })
    }
}
