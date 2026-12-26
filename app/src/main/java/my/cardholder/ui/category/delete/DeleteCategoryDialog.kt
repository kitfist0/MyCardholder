package my.cardholder.ui.category.delete

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import dagger.hilt.android.AndroidEntryPoint
import my.cardholder.ui.base.BaseComposeDialogFragment

@AndroidEntryPoint
class DeleteCategoryDialog : BaseComposeDialogFragment() {

    override val viewModel: DeleteCategoryViewModel by viewModels()

    @Composable
    override fun Sheet() {
        DeleteCategorySheet(viewModel = viewModel)
    }
}
