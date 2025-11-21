package mx.nancrow.gallery.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import mx.nancrow.gallery.data.local.GalleryDatabase
import mx.nancrow.gallery.data.local.dao.PhotoStateDao
import mx.nancrow.gallery.data.local.dao.AlbumDao         // <-- IMPORTANTE
import mx.nancrow.gallery.data.datasource.MediaStoreDataSource
import mx.nancrow.gallery.data.repository.DefaultGalleryRepository
import mx.nancrow.gallery.data.repository.GalleryRepository

@Module
@InstallIn(SingletonComponent::class)
object GalleryDataModule {

    // ---------- ROOM DB ----------
    @Provides
    @Singleton
    fun provideGalleryDatabase(
        @ApplicationContext context: Context
    ): GalleryDatabase {
        return Room.databaseBuilder(
            context,
            GalleryDatabase::class.java,
            "gallery.db"
        )
            .fallbackToDestructiveMigration() // si ya lo tienes, mantenlo
            .build()
    }

    @Provides
    fun providePhotoStateDao(
        db: GalleryDatabase
    ): PhotoStateDao = db.photoStateDao()

    @Provides
    fun provideAlbumDao(
        db: GalleryDatabase
    ): AlbumDao = db.albumDao()              // <-- AQUÍ PROVEEMOS AlbumDao

    // ---------- DATA SOURCE (MediaStore) ----------
    @Provides
    @Singleton
    fun provideMediaStoreDataSource(
        @ApplicationContext context: Context
    ): MediaStoreDataSource = MediaStoreDataSource(context)

    // ---------- REPOSITORY ----------
// mx/nancrow/gallery/di/GalleryDataModule.kt
    @Provides
    @Singleton
    fun provideGalleryRepository(
        mediaStoreDataSource: MediaStoreDataSource,
        photoStateDao: PhotoStateDao,
        albumDao: AlbumDao,
        @ApplicationContext context: Context
    ): GalleryRepository {
        return DefaultGalleryRepository(
            mediaStore = mediaStoreDataSource,
            photoStateDao = photoStateDao,
            albumDao = albumDao,
            appContext = context
        )
    }

}
