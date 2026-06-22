package com.piashcse.hilt_mvvm_compose_movie.ui.screens.mainscreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.piashcse.hilt_mvvm_compose_movie.data.repository.remote.celebrity.CelebrityRepositoryImpl
import com.piashcse.hilt_mvvm_compose_movie.data.repository.remote.movie.MovieRepositoryImpl
import com.piashcse.hilt_mvvm_compose_movie.data.repository.remote.tvseries.TvSeriesRepositoryImpl
import com.piashcse.hilt_mvvm_compose_movie.utils.network.DataState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import javax.inject.Inject
//Khai báo sử dụng ViewModel được quản lý bới Hilt
@HiltViewModel
class MainViewModel @Inject constructor(   //Hilt sẽ cung cấp các repository cho ViewModel
    private val movieRepo: MovieRepositoryImpl,    //Xử lý phim.
    private val tvSeriesRepo: TvSeriesRepositoryImpl, //Xử lý tvseries
    private val celebrityRepo: CelebrityRepositoryImpl //Xử lý người nổi tiếng
) : ViewModel() {
//Khúc này chứa toàn bộ dữ liệu cần hiển thị như : danh sách thể loại phim, Kết quả tìm kiếm,...
    private val _uiState = MutableStateFlow(MainUiState())  //uiState là dữ liệu có thể bị thay đổi
    val uiState: StateFlow<MainUiState> get()  = _uiState.asStateFlow() //khi ui thay đổi compose sẽ tự cập nhật lại
//Khúc này để lưu thể loại mà mình tìm kiếm ví đang coi tvseries or phim
// UI biết phải tìm kiếm tvseries thay vì phim mục đích là lấy danh sách từ API
    fun setSelectedSearchType(type: Int) {
        _uiState.value = _uiState.value.copy(selectedSearchType = type)
    }
//Chỗ này là bắt đầu tải trang rồi nè -->
    fun loadGenres() {
        viewModelScope.launch {
            movieRepo.genreList() //Gọi API đồ đó :)
                .onStart {
                    _uiState.value = _uiState.value.copy(isLoading = true, error = null) //<-- nó đây
                }
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = exception) //Nếu thành công
                }
                .collect { result ->
                    when (result) {
                        is DataState.Success -> {
                            _uiState.value = _uiState.value.copy(
                                genres = result.data, //-->Lưu danh sách vào data
                                isLoading = false
                            )
                        }
                        is DataState.Error -> {
                            _uiState.value = _uiState.value.copy( //Nếu thất bại thì thông báo lỗi
                                isLoading = false,
                                error = result.exception
                            )
                        }
                        is DataState.Loading -> {
                            _uiState.value = _uiState.value.copy(isLoading = true) //Ngoại lệ
                            //Catch nó sẽ bắt các lỗi như mất mạng , time out, lỗi sever :))
                        }
                    }
                }
        }
    }
//Tìm tên phim
    fun searchMovies(searchKey: String) {
        // Update the search query
        _uiState.value = _uiState.value.copy(movieSearchQuery = searchKey) //Tìm kiếm theo từ khóa
    //Kiễm tra rỗng nếu ngưười dùng xóa hết nội dung thì xóa kết quả tìm kím :v
    //thì sẽ trở về trang ban đầu
        if (searchKey.trim().isEmpty()) {
            _uiState.value = _uiState.value.copy(
                movieSearchResults = emptyList(),
                isMovieSearchLoading = false
            )
            return
        }
        //Gọi API để tìm cái phim đó
        viewModelScope.launch {
            movieRepo.movieSearch(searchKey) //Nó đây nè :v
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isMovieSearchLoading = false,
                        error = exception
                    )
                }
                //Nếu tìm được
                .collect { result ->
                    when (result) {
                        is DataState.Success -> {
                            _uiState.value = _uiState.value.copy(
                                movieSearchResults = result.data.results, //thì hiện ra danh sách phim
                                isMovieSearchLoading = false
                            )
                        }
                        is DataState.Error -> {    //Lỗi
                            _uiState.value = _uiState.value.copy(
                                isMovieSearchLoading = false,
                                error = result.exception
                            )
                        }
                        is DataState.Loading -> {
                            _uiState.value = _uiState.value.copy(
                                isMovieSearchLoading = true,
                                error = null
                            )
                        }
                    }
                }
        }
    }
//Tương tự cái này để kiếm tvseries
    fun searchTvSeries(searchKey: String) {
        // Update the search query
        _uiState.value = _uiState.value.copy(tvSeriesSearchQuery = searchKey)
        
        if (searchKey.trim().isEmpty()) {
            _uiState.value = _uiState.value.copy(
                tvSeriesSearchResults = emptyList(),
                isTvSeriesSearchLoading = false
            )
            return
        }
        
        viewModelScope.launch {
            tvSeriesRepo.searchTvSeries(searchKey)
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isTvSeriesSearchLoading = false,
                        error = exception
                    )
                }
                .collect { result ->
                    when (result) {
                        is DataState.Success -> {
                            _uiState.value = _uiState.value.copy(
                                tvSeriesSearchResults = result.data.results,
                                isTvSeriesSearchLoading = false
                            )
                        }
                        is DataState.Error -> {
                            _uiState.value = _uiState.value.copy(
                                isTvSeriesSearchLoading = false,
                                error = result.exception
                            )
                        }
                        is DataState.Loading -> {
                            _uiState.value = _uiState.value.copy(
                                isTvSeriesSearchLoading = true,
                                error = null
                            )
                        }
                    }
                }
        }
    }
//Tìm ngừ nổi tiếng :v sau này Hải sẽ là một người nổi tiếng (celebrity)
    fun searchCelebrities(searchKey: String) {
        // Update the search query
        _uiState.value = _uiState.value.copy(celebritySearchQuery = searchKey)
        
        if (searchKey.trim().isEmpty()) {
            _uiState.value = _uiState.value.copy(
                celebritySearchResults = emptyList(),
                isCelebritySearchLoading = false
            )
            return
        }
        
        viewModelScope.launch {
            celebrityRepo.searchCelebrity(searchKey)
                .catch { exception ->
                    _uiState.value = _uiState.value.copy(
                        isCelebritySearchLoading = false,
                        error = exception
                    )
                }
                .collect { result ->
                    when (result) {
                        is DataState.Success -> {
                            _uiState.value = _uiState.value.copy(
                                celebritySearchResults = result.data.results,
                                isCelebritySearchLoading = false
                            )
                        }
                        is DataState.Error -> {
                            _uiState.value = _uiState.value.copy(
                                isCelebritySearchLoading = false,
                                error = result.exception
                            )
                        }
                        is DataState.Loading -> {
                            _uiState.value = _uiState.value.copy(
                                isCelebritySearchLoading = true,
                                error = null
                            )
                        }
                    }
                }
        }
    }
}
