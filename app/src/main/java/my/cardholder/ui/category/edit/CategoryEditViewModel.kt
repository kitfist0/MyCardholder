package my.cardholder.ui.category.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import my.cardholder.R
import my.cardholder.data.CategoryRepository
import my.cardholder.data.model.Category
import my.cardholder.ui.base.BaseViewModel
import my.cardholder.ui.navigation.CategoryEditRoute
import my.cardholder.ui.navigation.DeleteCategoryRoute
import my.cardholder.ui.navigation.requireArgument
import my.cardholder.util.Text

@HiltViewModel
class CategoryEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val categoryRepository: CategoryRepository,
) : BaseViewModel() {

    private val categoryId = savedStateHandle.requireArgument(CategoryEditRoute::categoryId)

    private var enteredCategoryName: String? = null

    private val _state = MutableStateFlow<CategoryEditState>(CategoryEditState.Loading)
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val categoryName = categoryRepository.getCategoryNameById(categoryId).orEmpty()
            _state.value = CategoryEditState.Success(
                titleRes = if (categoryId != Category.NEW_CATEGORY_ID) {
                    R.string.category_edit_category_toolbar_title
                } else {
                    R.string.category_edit_new_category_toolbar_title
                },
                isNewCategory = categoryId == Category.NEW_CATEGORY_ID,
                categoryName = categoryName,
            )
        }
    }

    fun onDeleteButtonClicked() {
        navigate(DeleteCategoryRoute(categoryId))
    }

    fun onCategoryNameChanged(categoryName: String?) {
        enteredCategoryName = categoryName
    }

    fun onOkFabClicked() {
        viewModelScope.launch {
            val categoryName = enteredCategoryName?.trim()
            when {
                categoryName.isNullOrEmpty() ->
                    showSnack(
                        Text.Resource(R.string.category_edit_name_is_empty_error_message)
                    )
                categoryName.equals(Category.NULL_NAME, ignoreCase = true) ->
                    showSnack(
                        Text.Resource(R.string.category_edit_name_is_forbidden_error_message)
                    )
                categoryName.length > Category.MAX_NAME_LENGTH ->
                    showSnack(
                        Text.ResourceAndParams(
                            R.string.category_edit_name_is_long_error_message,
                            listOf(Category.MAX_NAME_LENGTH),
                        )
                    )
                isNameOfAnotherCategory(categoryName) ->
                    showSnack(
                        Text.Resource(R.string.category_edit_name_is_taken_error_message)
                    )
                else ->
                    categoryRepository.upsertCategoryIfCategoryNameIsNew(categoryId, categoryName)
                        .also { navigateUp() }
            }
        }
    }

    /** Names are unique, so the category would be neither renamed nor created */
    private suspend fun isNameOfAnotherCategory(categoryName: String): Boolean {
        val categoryIdWithSuchName = categoryRepository.getCategoryIdByName(categoryName)
        return categoryIdWithSuchName != null && categoryIdWithSuchName != categoryId
    }
}
