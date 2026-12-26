package my.cardholder.ui.category.edit

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeFragment

@AndroidEntryPoint
class CategoryEditFragment : BaseComposeFragment() {

    override val viewModel: CategoryEditViewModel by viewModels()

    @Composable
    override fun Screen() {
        CategoryEditScreen(viewModel = viewModel, snackbarHostState = snackbarHostState)
    }
}
