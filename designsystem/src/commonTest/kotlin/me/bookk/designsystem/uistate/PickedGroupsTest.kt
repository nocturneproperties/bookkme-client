package me.bookk.designsystem.uistate

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class PickedGroupsTest {

    private data class GroupedOption(
        override val pickerItemId: String,
        override val displayName: StringDesc,
        override val group: PickerGroup?,
    ) : PickerPresentation()

    private class Fixture {
        val hair = PickerGroup("hair", "Hair".desc())
        val nails = PickerGroup("nails", "Nails".desc())
        val state = GroupedPickerState<GroupedOption>()

        fun option(id: String, group: PickerGroup?): GroupedOption {
            return GroupedOption(id, id.desc(), group)
        }

        fun select(vararg options: GroupedOption) {
            state.replaceSelected(options.map { state.createPickedItem(it, 1) })
        }
    }

    private fun List<PickedGroup<GroupedOption>>.ids(): List<Pair<String?, List<String>>> {
        return map { group -> group.group?.id to group.items.map { it.item.pickerItemId } }
    }

    @Test
    fun `puts picked items under their group in the order groups were first picked`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.select(
                fixture.option("cut", fixture.hair),
                fixture.option("manicure", fixture.nails),
                fixture.option("color", fixture.hair),
            )

            whenn()
            val result = fixture.state.pickedGroups()

            then()
            assertEquals(
                listOf("hair" to listOf("cut", "color"), "nails" to listOf("manicure")),
                result.ids(),
            )
        }

    @Test
    fun `keeps the group name of each group`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.select(fixture.option("cut", fixture.hair))

        whenn()
        val result = fixture.state.pickedGroups()

        then()
        assertEquals(listOf<StringDesc?>("Hair".desc()), result.map { it.group?.name })
    }

    @Test
    fun `puts items without a group into one group without a name`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.select(fixture.option("cut", null), fixture.option("beard", null))

        whenn()
        val result = fixture.state.pickedGroups()

        then()
        assertEquals(listOf(null to listOf("cut", "beard")), result.ids())
    }

    @Test
    fun `returns no groups when nothing is picked`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val result = fixture.state.pickedGroups()

        then()
        assertEquals(emptyList<Pair<String?, List<String>>>(), result.ids())
    }
}

private class GroupedPickedItem<T : PickerPresentation>(
    override val item: T,
    override var quantity: Int,
) : PickedItem<T>

private class GroupedPickerState<T : PickerPresentation> : QuantitySelectPickerState<T> {
    override var id: String = "picker"
    override var isVisible: Boolean = true
    override var pickerTitle: StringDesc = "".desc()
    override var pickerType: SingleSelectFieldState.PickerType =
        SingleSelectFieldState.PickerType.BOTTOM_SHEET
    override var placeholder: StringDesc? = null
    override val options: MutableList<T> = mutableListOf()
    override val selectedItems: MutableList<PickedItem<T>> = mutableListOf()
    override var isFirstPickHappened: Boolean = false
    override var onItemsPicked: (List<T>) -> Unit = {}
    override var onItemsRemoveRequested: (List<T>) -> Unit = {}
    override var onQuantityIncreaseRequested: (T) -> Unit = {}
    override var onQuantityDecreaseRequested: (T) -> Unit = {}
    override var addItemText: StringDesc = "".desc()
    override var isEditable: Boolean = true
    override var isQuantityEditable: Boolean = true

    override fun refreshIdentity() = Unit

    override fun createPickedItem(item: T, quantity: Int): PickedItem<T> {
        return GroupedPickedItem(item, quantity)
    }

    override fun replaceOptions(options: List<T>) {
        this.options.clear()
        this.options += options
    }

    override fun replaceSelected(selected: List<PickedItem<T>>) {
        selectedItems.clear()
        selectedItems += selected
        isFirstPickHappened = true
    }
}
