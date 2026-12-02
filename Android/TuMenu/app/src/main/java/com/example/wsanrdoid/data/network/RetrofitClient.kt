package com.example.wsanrdoid.data.network

import android.util.Log
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL =
        "http://10.103.237.126/tu_menu/"

    private const val TAG = "TuMenuRed"

    private val clienteBase: OkHttpClient by lazy {

        OkHttpClient.Builder()

            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(180, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .callTimeout(240, TimeUnit.SECONDS)

            .retryOnConnectionFailure(false)

            .addInterceptor { chain ->

                val solicitud = chain.request()
                val metodo = solicitud.method
                val ruta = solicitud.url.encodedPath
                val inicio = System.nanoTime()

                Log.d(
                    TAG,
                    "INICIO: $metodo $ruta"
                )

                try {

                    val respuesta = chain.proceed(solicitud)

                    val duracion = TimeUnit.NANOSECONDS
                        .toMillis(System.nanoTime() - inicio)

                    Log.d(
                        TAG,
                        "RESPUESTA: $metodo $ruta | " +
                                "HTTP ${respuesta.code} | " +
                                "${duracion} ms"
                    )

                    respuesta

                } catch (e: IOException) {

                    val duracion = TimeUnit.NANOSECONDS
                        .toMillis(System.nanoTime() - inicio)

                    Log.e(
                        TAG,
                        "ERROR DE RED: $metodo $ruta | " +
                                "${e.javaClass.simpleName} | " +
                                "${duracion} ms"
                    )

                    throw e

                } catch (e: Exception) {

                    Log.e(
                        TAG,
                        "ERROR: $metodo $ruta | " +
                                e.javaClass.simpleName
                    )

                    throw e
                }
            }

            .build()
    }

    private val clienteConsultas: OkHttpClient by lazy {

        clienteBase.newBuilder()
            .retryOnConnectionFailure(true)
            .build()
    }

    private val clienteEscritura: OkHttpClient by lazy {

        clienteBase.newBuilder()
            .retryOnConnectionFailure(false)
            .build()
    }

    private val fabricaLlamadas = okhttp3.Call.Factory { solicitud ->

        if (solicitud.method == "GET") {

            clienteConsultas.newCall(solicitud)

        } else {

            clienteEscritura.newCall(solicitud)
        }
    }

    val api: UserApiService by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .callFactory(fabricaLlamadas)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(UserApiService::class.java)
    }
}