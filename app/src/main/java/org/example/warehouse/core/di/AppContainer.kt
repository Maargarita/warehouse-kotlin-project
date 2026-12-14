package org.example.warehouse.core.di

import android.content.Context
import androidx.room.Room
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.example.warehouse.BuildConfig
import org.example.warehouse.data.api.AuthInterceptor
import org.example.warehouse.data.api.WarehouseApi
import org.example.warehouse.data.local.AppDatabase
import org.example.warehouse.data.repository.AuthRepository
import org.example.warehouse.data.repository.MovementRepository
import org.example.warehouse.data.repository.ProductRepository
import org.example.warehouse.data.repository.ReferenceRepository
import org.example.warehouse.data.session.SessionManager
import org.example.warehouse.data.sync.NetworkMonitor
import org.example.warehouse.data.sync.SyncManager
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.time.Duration

object AppContainer {

    lateinit var appContext: Context
        private set

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val session: SessionManager by lazy { SessionManager(appContext) }

    val networkMonitor: NetworkMonitor by lazy { NetworkMonitor(appContext) }

    private val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val okHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(session))
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            })
            .connectTimeout(Duration.ofSeconds(10))
            .readTimeout(Duration.ofSeconds(20))
            .build()
    }

    private val retrofit by lazy {
        retrofit2.Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttp)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    val api: WarehouseApi by lazy { retrofit.create(WarehouseApi::class.java) }

    private val db: AppDatabase by lazy {
        Room.databaseBuilder(appContext, AppDatabase::class.java, "warehouse.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    val productDao get() = db.productDao()
    val inventoryDao get() = db.inventoryDao()
    val movementDao get() = db.movementDao()
    val referenceDao get() = db.referenceDao()

    val syncManager: SyncManager by lazy { SyncManager(api, movementDao, networkMonitor) }

    val authRepository: AuthRepository by lazy { AuthRepository(api, session) }
    val productRepository: ProductRepository by lazy { ProductRepository(api, productDao, inventoryDao) }
    val movementRepository: MovementRepository by lazy { MovementRepository(api, movementDao, syncManager, networkMonitor) }
    val referenceRepository: ReferenceRepository by lazy { ReferenceRepository(api, referenceDao) }
}
