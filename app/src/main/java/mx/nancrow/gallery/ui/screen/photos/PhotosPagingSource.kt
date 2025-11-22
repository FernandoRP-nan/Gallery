package mx.nancrow.gallery.ui.screen.photos

import androidx.paging.PagingSource
import androidx.paging.PagingState
import mx.nancrow.gallery.data.model.Photo
import mx.nancrow.gallery.data.repository.GalleryRepository

class PhotosPagingSource(
    private val repository: GalleryRepository
) : PagingSource<Int, Photo>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Photo> {
        return try {
            val pageIndex = params.key ?: 0
            val pageSize = params.loadSize
            val offset = pageIndex * pageSize

            val totalCount = repository.getPhotosCount()
            if (offset >= totalCount) {
                return LoadResult.Page(
                    data = emptyList(),
                    prevKey = if (pageIndex == 0) null else pageIndex - 1,
                    nextKey = null
                )
            }

            val page = repository.getPhotosPage(offset, pageSize)

            val nextKey = if (offset + page.size < totalCount) {
                pageIndex + 1
            } else {
                null
            }

            LoadResult.Page(
                data = page,
                prevKey = if (pageIndex == 0) null else pageIndex - 1,
                nextKey = nextKey
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Photo>): Int? {
        val anchorPosition = state.anchorPosition ?: return null
        val anchorPage = state.closestPageToPosition(anchorPosition) ?: return null
        return anchorPage.prevKey?.plus(1) ?: anchorPage.nextKey?.minus(1)
    }
}
