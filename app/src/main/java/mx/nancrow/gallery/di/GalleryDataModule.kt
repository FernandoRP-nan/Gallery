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
import mx.nancrow.gallery.data.datasource.MediaStoreDataSource
import mx.nancrow.gallery.data.local.dao.AlbumDao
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
            .fallbackToDestructiveMigration() // <-- añade esto
            .build()
    }

    @Provides
    fun providePhotoStateDao(
        db: GalleryDatabase
    ): PhotoStateDao = db.photoStateDao()

    // ---------- DATA SOURCE (MediaStore) ----------
    // Si tu MediaStoreDataSource ya tiene @Inject constructor,
    // Hilt puede crearlo solo. Esto es opcional.
    @Provides
    @Singleton
    fun provideMediaStoreDataSource(
        @ApplicationContext context: Context
    ): MediaStoreDataSource = MediaStoreDataSource(context)

    // ---------- REPOSITORY ----------

    @Provides
    @Singleton
    fun provideGalleryRepository(
        mediaStoreDataSource: MediaStoreDataSource,
        photoStateDao: PhotoStateDao,
        albumDao: AlbumDao
    ): GalleryRepository =
        DefaultGalleryRepository(
            mediaStore = mediaStoreDataSource,
            photoStateDao = photoStateDao,
            albumDao = albumDao
        )
}
