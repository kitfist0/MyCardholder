package my.cardholder.ui.category.delete

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import my.cardholder.data.CategoryRepository
import my.cardholder.ui.base.BaseViewModel
import my.cardholder.ui.navigation.CategoryListRoute
import my.cardholder.ui.navigation.DeleteCategoryRoute
import my.cardholder.ui.navigation.requireArgument

@HiltViewModel
class DeleteCategoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val categoryRepository: CategoryRepository,
) : BaseViewModel() {

    private val categoryId = savedStateHandle.requireArgument(DeleteCategoryRoute::categoryId)

    private val _state = MutableStateFlow(
        DeleteCategoryState(categoryName = "")
    )
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            categoryRepository.getCategoryNameById(categoryId)?.let { categoryName ->
                _state.value = DeleteCategoryState(categoryName = categoryName)
            }
        }
    }

    fun onDeleteConfirmationButtonClicked() {
        viewModelScope.launch {
            categoryRepository.deleteCategoryById(categoryId)
            navigate(CategoryListRoute, popUpTo = CategoryListRoute::class)
        }
    }
}
