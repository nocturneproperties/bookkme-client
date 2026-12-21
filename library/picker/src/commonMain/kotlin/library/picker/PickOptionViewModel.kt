package library.picker

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.asImageUrl
import library.picker.PickerNavigationDestination.FinishWithResult
import library.picker.PickerScreenArgs.Choice
import library.picker.state.PickOptionItem
import library.picker.state.PickOptionState
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.BooleanState
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.action
import me.bookk.designsystem.uistate.simple.EmptyState

class PickOptionViewModel(
    private val pickArgs: PickerScreenArgs,
    private val factory: PickOptionStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    private var options = listOf<PickOptionItem>()

    val uiState: PickOptionState = factory.createPickOptionState().setup()
    private val select: AppBarActionState = uiState.appBar.action(
        contentDescription = DesignSystem.strings.action_select.desc(),
        onClick = weakVMClosure { it.onItemsPicked() },
    ).apply {
        isVisible = pickArgs.choice == Choice.MULTIPLE
        isEnabled = false
    }

    init {
        uiState.appBar.actions.replace(listOf(select))
    }

    private fun PickOptionState.setup() = apply {
        appBar.size = TopBarSize.SMALL
        appBar.title = pickArgs.title.desc()
        appBar.onBackClick = weakVMClosure { vm ->
            vm.uiState.navigation.push(PickerNavigationDestination.Back)
        }

        val items = pickArgs.options.map {
            factory.createPickOptionItem().apply {
                id = it.data.key
                identity = it.data
                icon = it.iconUrl?.asImageUrl()
                checkBox.text = it.data.value.desc()
                checkBox.isChecked = false
                checkBox.onCheckedChange = weakVMClosure { vm, _ -> vm.onItemSelected(checkBox) }
            }
        }
        options = items
        filteredOptions.replace(items)
        filteredOptions.isInitialLoading = false
        filteredOptions.emptyState = EmptyState(
            image = DesignSystem.images.empty,
            label = DesignSystem.strings.list_empty.desc(),
        )

        queryField.placeholder = DesignSystem.strings.action_search.desc()
        queryField.onTextChanged = weakVMClosure { vm, text -> vm.onFilterChanged(text) }

        selectAllButton.onClick = weakVMClosure { it.onSelectAllClick() }
        renderSelectAllButton()
    }

    private fun PickOptionState.renderSelectAllButton() {
        val visibleOptions = filteredOptions.items
        selectAllButton.isVisible =
            pickArgs.choice == Choice.MULTIPLE && visibleOptions.isNotEmpty()
        selectAllButton.text = if (visibleOptions.areAllChecked()) {
            DesignSystem.strings.action_unselect_all.desc()
        } else {
            DesignSystem.strings.action_select_all.desc()
        }
    }

    private fun List<PickOptionItem>.areAllChecked(): Boolean {
        return isNotEmpty() && all { it.checkBox.isChecked }
    }

    private fun onSelectAllClick() {
        val visibleOptions = uiState.filteredOptions.items
        val isChecked = !visibleOptions.areAllChecked()
        visibleOptions.forEach { it.checkBox.isChecked = isChecked }
        select.isEnabled = options.any { it.checkBox.isChecked }
        uiState.renderSelectAllButton()
    }

    private fun onItemsPicked() {
        val pickedItems = options.filter { it.checkBox.isChecked }.map { it.identity }
        if (pickedItems.isEmpty()) return
        uiState.navigation.push(FinishWithResult(pickArgs.id, pickedItems))
    }

    private fun onFilterChanged(newFilter: String) {
        uiState.queryField.text = newFilter
        val filtered = options.filter {
            it.identity.value.contains(newFilter, ignoreCase = true)
        }
        uiState.filteredOptions.replace(filtered)
        select.isEnabled = filtered.isNotEmpty() &&
            filtered.any { it.checkBox.isChecked }
        uiState.renderSelectAllButton()
    }

    private fun onItemSelected(item: BooleanState) {
        options.forEach { item ->
            item.checkBox.isChecked = item.checkBox.isChecked && pickArgs.choice == Choice.MULTIPLE
        }
        item.isChecked = !item.isChecked
        select.isEnabled = options.any { it.checkBox.isChecked }
        uiState.renderSelectAllButton()
        if (pickArgs.choice == Choice.SINGLE) {
            onItemsPicked()
        }
    }
}
