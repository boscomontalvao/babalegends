package com.babalegends.feature.group

import com.babalegends.core.ui.GroupContextUiState
import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.CardResponseDto
import com.babalegends.data.dto.GroupRole
import com.babalegends.data.dto.UpdateGroupCardRequestDto
import com.babalegends.data.dto.VoteCategory
import kotlin.math.roundToInt

data class MemberRowUiModel(
    val userId: String,
    val name: String,
    val pictureUrl: String?,
    val role: GroupRole,
    val overall: Int,
    val calibrated: Boolean,
    val isCurrentUser: Boolean,
)

enum class CardEditTab {
    ATTRIBUTES,
    OVERALL,
}

data class EditMemberCardUiState(
    val selectedTab: CardEditTab = CardEditTab.ATTRIBUTES,
    val originalCard: CardResponseDto,
    val attributeTextInputs: Map<VoteCategory, String>,
    val overallTextInput: String,
    val isSaving: Boolean = false,
    val saveErrorMessage: UiText? = null,
) {
    val isUncalibrated: Boolean
        get() = originalCard.calibrated == false

    val parsedOverallValue: Int?
        get() = parseScore(overallTextInput)

    val effectiveOverallValue: Int
        get() = parsedOverallValue ?: originalCard.overall

    val isOverallChanged: Boolean
        get() = parsedOverallValue != null && parsedOverallValue != originalCard.overall

    val liveOverall: Int
        get() = if (selectedTab == CardEditTab.OVERALL) {
            effectiveOverallValue
        } else {
            val sum = ORDERED_ATTRIBUTES.sumOf { effectiveAttributeValue(it) }
            (sum / ORDERED_ATTRIBUTES.size.toDouble()).roundToInt().coerceIn(MIN_SCORE, MAX_SCORE)
        }

    val previewCard: CardResponseDto
        get() = originalCard.copy(
            overall = liveOverall,
            pace = effectiveAttributeValue(VoteCategory.PACE),
            shooting = effectiveAttributeValue(VoteCategory.SHOOTING),
            passing = effectiveAttributeValue(VoteCategory.PASSING),
            dribbling = effectiveAttributeValue(VoteCategory.DRIBBLING),
            defending = effectiveAttributeValue(VoteCategory.DEFENDING),
            physicality = effectiveAttributeValue(VoteCategory.PHYSICALITY),
        )

    val canSave: Boolean
        get() {
            if (isSaving) return false
            return when (selectedTab) {
                CardEditTab.OVERALL -> {
                    val parsed = parsedOverallValue ?: return false
                    parsed != originalCard.overall || isUncalibrated
                }
                CardEditTab.ATTRIBUTES -> {
                    val allValid = ORDERED_ATTRIBUTES.all { parsedAttributeValue(it) != null }
                    if (!allValid) return false
                    ORDERED_ATTRIBUTES.any { isAttributeChanged(it) } || isUncalibrated
                }
            }
        }

    fun originalAttributeValue(category: VoteCategory): Int = when (category) {
        VoteCategory.PACE -> originalCard.pace
        VoteCategory.SHOOTING -> originalCard.shooting
        VoteCategory.PASSING -> originalCard.passing
        VoteCategory.DRIBBLING -> originalCard.dribbling
        VoteCategory.DEFENDING -> originalCard.defending
        VoteCategory.PHYSICALITY -> originalCard.physicality
        VoteCategory.OVERALL -> originalCard.overall
    }

    fun attributeTextValue(category: VoteCategory): String =
        attributeTextInputs[category] ?: originalAttributeValue(category).toString()

    fun parsedAttributeValue(category: VoteCategory): Int? =
        parseScore(attributeTextValue(category))

    fun effectiveAttributeValue(category: VoteCategory): Int =
        parsedAttributeValue(category) ?: originalAttributeValue(category)

    fun isAttributeChanged(category: VoteCategory): Boolean {
        val parsed = parsedAttributeValue(category) ?: return false
        return parsed != originalAttributeValue(category)
    }

    fun buildRequest(): UpdateGroupCardRequestDto? {
        if (!canSave) return null
        return when (selectedTab) {
            CardEditTab.OVERALL -> UpdateGroupCardRequestDto(overall = parsedOverallValue)
            CardEditTab.ATTRIBUTES -> {
                val changedAttributes = buildMap {
                    ORDERED_ATTRIBUTES.forEach { category ->
                        val parsed = parsedAttributeValue(category) ?: return null
                        if (parsed != originalAttributeValue(category)) {
                            put(category, parsed)
                        }
                    }
                }
                if (changedAttributes.isNotEmpty()) {
                    UpdateGroupCardRequestDto(attributes = changedAttributes)
                } else if (isUncalibrated) {
                    val allAttributes = ORDERED_ATTRIBUTES.associateWith { category ->
                        parsedAttributeValue(category) ?: originalAttributeValue(category)
                    }
                    UpdateGroupCardRequestDto(attributes = allAttributes)
                } else {
                    null
                }
            }
        }
    }

    companion object {
        const val MIN_SCORE = 0
        const val MAX_SCORE = 99
        const val MAX_SCORE_DIGITS = 2

        val ORDERED_ATTRIBUTES: List<VoteCategory> = listOf(
            VoteCategory.PACE,
            VoteCategory.SHOOTING,
            VoteCategory.PASSING,
            VoteCategory.DRIBBLING,
            VoteCategory.DEFENDING,
            VoteCategory.PHYSICALITY,
        )

        fun fromCard(card: CardResponseDto): EditMemberCardUiState = EditMemberCardUiState(
            selectedTab = CardEditTab.ATTRIBUTES,
            originalCard = card,
            attributeTextInputs = mapOf(
                VoteCategory.PACE to card.pace.toString(),
                VoteCategory.SHOOTING to card.shooting.toString(),
                VoteCategory.PASSING to card.passing.toString(),
                VoteCategory.DRIBBLING to card.dribbling.toString(),
                VoteCategory.DEFENDING to card.defending.toString(),
                VoteCategory.PHYSICALITY to card.physicality.toString(),
            ),
            overallTextInput = card.overall.toString(),
        )

        fun parseScore(raw: String): Int? {
            if (raw.isEmpty() || raw.any { !it.isDigit() }) return null
            val parsed = raw.toIntOrNull() ?: return null
            return parsed.takeIf { it in MIN_SCORE..MAX_SCORE }
        }
    }
}

data class MemberSheetUiState(
    val member: MemberRowUiModel,
    val isLoadingCard: Boolean = true,
    val card: CardResponseDto? = null,
    val cardErrorMessage: UiText? = null,
    val editState: EditMemberCardUiState? = null,
)

data class AddMemberSheetUiState(
    val emailInput: String = "",
    val emailError: UiText? = null,
    val generalError: UiText? = null,
    val isSubmitting: Boolean = false,
) {
    val canSubmit: Boolean
        get() {
            val trimmedEmail = emailInput.trim()
            return trimmedEmail.isNotEmpty() &&
                trimmedEmail.length <= EMAIL_MAX_LENGTH &&
                isValidEmail(trimmedEmail) &&
                emailError == null &&
                !isSubmitting
        }

    companion object {
        const val EMAIL_MAX_LENGTH = 150
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@([A-Za-z0-9-]+\\.)+[A-Za-z]{2,}$")

        fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email)
    }
}

sealed interface MemberConfirmationDialogState {
    val member: MemberRowUiModel

    data class ChangeRole(
        override val member: MemberRowUiModel,
        val targetRole: GroupRole,
    ) : MemberConfirmationDialogState

    data class RemoveOrLeave(
        override val member: MemberRowUiModel,
        val isLeavingSelf: Boolean,
    ) : MemberConfirmationDialogState
}

data class MembersUiState(
    val isLoading: Boolean = true,
    val isNotFound: Boolean = false,
    val errorMessage: UiText? = null,
    val groupContext: GroupContextUiState = GroupContextUiState(),
    val members: List<MemberRowUiModel> = emptyList(),
    val addMemberSheet: AddMemberSheetUiState? = null,
    val selectedMemberSheet: MemberSheetUiState? = null,
    val confirmationDialog: MemberConfirmationDialogState? = null,
    val isSubmittingAction: Boolean = false,
    val actionErrorMessage: UiText? = null,
) {
    val isActiveUserAdmin: Boolean
        get() = groupContext.activeGroupRole == GroupRole.ADMIN
}
