package mx.nancrow.gallery.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import mx.nancrow.gallery.data.repository.GalleryRepository
import mx.nancrow.gallery.data.repository.MediaStoreGalleryRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class GalleryModule {

    @Binds
    @Singleton
    abstract fun bindGalleryRepository(
        impl: MediaStoreGalleryRepository
    ): GalleryRepository
}
