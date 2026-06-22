package com.piashcse.hilt_mvvm_compose_movie.ui.screens.favorite.tvseries

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.piashcse.hilt_mvvm_compose_movie.data.model.tv_series_detail.TvSeriesDetail
import com.piashcse.hilt_mvvm_compose_movie.data.repository.local.tvseries.LocalTvSeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
//Repository này làm việc với cơ sở dữ liệu cục bộ để lưu và truy xuất danh sách TV Series yêu thích
@HiltViewModel
class FavoriteTvSeriesViewModel @Inject constructor(
    private val localTvSeriesRepo: LocalTvSeriesRepository,
) : ViewModel() {
    private val _favoriteTvSeries = MutableStateFlow<List<TvSeriesDetail?>>(arrayListOf())
    val favoriteTvSeries get() = _favoriteTvSeries.asStateFlow()  //Có thể thay đổi dữ liệu trong ViewModel

    fun favoriteTvSeriesFromDB() {
        viewModelScope.launch {
            _favoriteTvSeries.value = localTvSeriesRepo.favoriteTvSeries() //Lưu danh sách yêu thích
        }
    }
//Xóa yêu thích khỏi danh sách
    fun removeTvSeriesFromDB(tvSeries: Int) {
        viewModelScope.launch {
            localTvSeriesRepo.removeTvSeriesById(tvSeries)
        }
    }
}