package my.cardholder.ui.category.list

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class CategoryListFragment : BaseComposeFragment() {

    override val viewModel: CategoryListViewModel by viewModels()

    @Composable
    override fun Screen() {
        CategoryListScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
