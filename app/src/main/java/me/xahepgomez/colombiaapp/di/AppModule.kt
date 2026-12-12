package me.xahepgomez.colombiaapp.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import me.xahepgomez.colombiaapp.data.local.ColombiaDatabase
import me.xahepgomez.colombiaapp.data.local.VisitedPlaceDao
import me.xahepgomez.colombiaapp.data.network.ConnectivityManagerNetworkMonitor
import me.xahepgomez.colombiaapp.data.network.NetworkMonitor
import me.xahepgomez.colombiaapp.data.repository.AuthRepository
import me.xahepgomez.colombiaapp.data.repository.FirebaseAuthRepository
import me.xahepgomez.colombiaapp.data.repository.HybridPlacesRepository
import me.xahepgomez.colombiaapp.data.repository.PlacesRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppProvidesModule {

    @Provides
    @Singleton
    fun provideColombiaDatabase(
        @ApplicationContext context: Context
    ): ColombiaDatabase = Room.databaseBuilder(
        context,
        ColombiaDatabase::class.java,
        "colombia_app.db"
    ).build()

    @Provides
    fun provideVisitedPlaceDao(database: ColombiaDatabase): VisitedPlaceDao =
        database.visitedPlaceDao()

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindsModule {

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(
        impl: ConnectivityManagerNetworkMonitor
    ): NetworkMonitor

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: FirebaseAuthRepository
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPlacesRepository(
        impl: HybridPlacesRepository
    ): PlacesRepository
}
