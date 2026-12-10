package quang.app.luckymoney

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import quang.app.luckymoney.data.repository.AppRepository
import quang.app.luckymoney.ui.screens.setup.EnvelopeCyclePhase
import quang.app.luckymoney.ui.screens.setup.SetupEnvelopeViewModel
import quang.app.luckymoney.utils.MoneyUtils

/** Test case cho ô nhập số tiền ở màn "Rút Lì Xì Ngay" → chuẩn bị phong bao. */
class MoneyUtilsAmountTest {

    @Test fun tc01_plainDigits() = assertEquals("500000", MoneyUtils.normalizeAmountDigits("500000"))

    @Test fun tc02_formattedTextFromField() = assertEquals("1234567", MoneyUtils.normalizeAmountDigits("1.234.567"))

    @Test fun tc03_leadingZerosStripped() = assertEquals("50", MoneyUtils.normalizeAmountDigits("00050"))

    @Test fun tc04_onlyZeroBecomesSingleZero() = assertEquals("0", MoneyUtils.normalizeAmountDigits("000"))

    @Test fun tc05_emptyStaysEmpty() = assertEquals("", MoneyUtils.normalizeAmountDigits(""))

    @Test fun tc06_pastedJunkFiltered() =
        assertEquals("200000", MoneyUtils.normalizeAmountDigits(" 200,000 ₫abc-"))

    @Test fun tc07_exactlyMaxAccepted() =
        assertEquals("99999999", MoneyUtils.normalizeAmountDigits("99.999.999"))

    @Test fun tc08_oneOverMaxRejected() = assertNull(MoneyUtils.normalizeAmountDigits("100000000"))

    @Test fun tc09_ninthDigitTypedRejected() = assertNull(MoneyUtils.normalizeAmountDigits("99.999.9999"))

    /** Bug gốc: 23 chữ số → vượt Long, toLongOrNull() = null → nút mờ nhưng ô vẫn giữ số. */
    @Test fun tc10_reportedHugeNumberRejected() =
        assertNull(MoneyUtils.normalizeAmountDigits("99.999.999.999.999.999.999"))

    @Test fun tc11_beyondLongRangeDoesNotCrash() = assertNull(MoneyUtils.normalizeAmountDigits("9".repeat(500)))

    @Test fun tc12_leadingZerosDoNotCountTowardLimit() =
        assertEquals("99999999", MoneyUtils.normalizeAmountDigits("0000099999999"))

    @Test fun tc13_nonAsciiDigitsIgnored() = assertEquals("12", MoneyUtils.normalizeAmountDigits("1٣2"))

    @Test fun tc14_groupThousandsMatchesDisplay() {
        assertEquals("99.999.999", MoneyUtils.groupThousands("99999999"))
        assertEquals("1.000", MoneyUtils.groupThousands("1000"))
        assertEquals("999", MoneyUtils.groupThousands("999"))
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SetupEnvelopeViewModelAmountTest {

    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    /** ViewModel ở trạng thái READY (phong bao đã mở, tờ tiền đã trồi ra). */
    private fun readyViewModel(): SetupEnvelopeViewModel {
        val vm = SetupEnvelopeViewModel(AppRepository())
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(EnvelopeCyclePhase.OPENING, vm.uiState.value.phase)
        vm.onOpenAnimDone()
        assertEquals(EnvelopeCyclePhase.READY, vm.uiState.value.phase)
        return vm
    }

    /** Gõ từng phím như người dùng thật: ô gửi lại toàn bộ text hiển thị + ký tự mới. */
    private fun SetupEnvelopeViewModel.typeKeys(keys: String) {
        keys.forEach { onAmountInput(uiState.value.formattedAmountText + it) }
    }

    @Test fun tc15_typingFormatsAndEnablesConfirm() = runTest(dispatcher) {
        val vm = readyViewModel()
        vm.typeKeys("500000")
        assertEquals("500.000", vm.uiState.value.formattedAmountText)
        assertEquals(500_000L, vm.uiState.value.amountValue)
        assertTrue(vm.uiState.value.canConfirm)
    }

    @Test fun tc16_displayAndValueAlwaysMatchWhenTypingPastLimit() = runTest(dispatcher) {
        val vm = readyViewModel()
        vm.typeKeys("9".repeat(23)) // đúng thao tác trong báo lỗi
        val s = vm.uiState.value
        assertEquals("99.999.999", s.formattedAmountText)
        assertEquals(99_999_999L, s.amountValue)
        assertEquals(MoneyUtils.groupThousands(s.amountValue.toString()), s.formattedAmountText)
        assertTrue("Nút Xác nhận phải bật ở mức tối đa", s.canConfirm)
        assertEquals("Mỗi phím vượt mức phải rung 1 lần", 15, s.amountLimitTrigger)
    }

    @Test fun tc17_pasteHugeNumberKeepsPreviousValue() = runTest(dispatcher) {
        val vm = readyViewModel()
        vm.typeKeys("200000")
        vm.onAmountInput("99999999999999999999999")
        assertEquals(200_000L, vm.uiState.value.amountValue)
        assertEquals("200.000", vm.uiState.value.formattedAmountText)
        assertEquals(1, vm.uiState.value.amountLimitTrigger)
    }

    @Test fun tc18_confirmAtMaxCreatesEnvelopeWithExactAmount() = runTest(dispatcher) {
        val vm = readyViewModel()
        vm.typeKeys("9".repeat(30))
        vm.onConfirm()
        val s = vm.uiState.value
        assertEquals(1, s.totalCount)
        assertEquals(99_999_999L, s.envelopes.single().amount)
        assertEquals(EnvelopeCyclePhase.CLOSING, s.phase)
    }

    @Test fun tc19_backspaceAfterLimitWorks() = runTest(dispatcher) {
        val vm = readyViewModel()
        vm.typeKeys("9".repeat(10))
        vm.onAmountInput(vm.uiState.value.formattedAmountText.dropLast(1)) // xoá 1 ký tự
        assertEquals("9.999.999", vm.uiState.value.formattedAmountText)
        assertEquals(9_999_999L, vm.uiState.value.amountValue)
    }

    @Test fun tc20_zeroOrEmptyCannotConfirm() = runTest(dispatcher) {
        val vm = readyViewModel()
        vm.typeKeys("000")
        assertFalse(vm.uiState.value.canConfirm)
        vm.onConfirm()
        assertEquals(0, vm.uiState.value.totalCount)
        assertEquals(EnvelopeCyclePhase.READY, vm.uiState.value.phase)
    }

    @Test fun tc21_inputIgnoredOutsideReadyPhase() = runTest(dispatcher) {
        val vm = SetupEnvelopeViewModel(AppRepository()) // CLOSED
        vm.onAmountInput("123")
        assertEquals("", vm.uiState.value.rawDigits)
        assertEquals(0, vm.uiState.value.amountLimitTrigger)
    }

    @Test fun tc22_doubleConfirmCreatesOnlyOneEnvelope() = runTest(dispatcher) {
        val vm = readyViewModel()
        vm.typeKeys("100000")
        vm.onConfirm()
        vm.onConfirm() // double-tap nút / phím Done
        assertEquals(1, vm.uiState.value.totalCount)
    }

    @Test fun tc23_manyMaxEnvelopesTotalHasNoOverflow() = runTest(dispatcher) {
        val vm = readyViewModel()
        repeat(200) {
            vm.typeKeys("99999999")
            vm.onConfirm()
            vm.onCloseDone(); vm.onFlyAnimDone(); vm.onSlideInAnimDone(); vm.onOpenAnimDone()
            assertEquals("Ô phải được reset sau mỗi phong bao", "", vm.uiState.value.rawDigits)
        }
        assertEquals(200, vm.uiState.value.totalCount)
        assertEquals(200L * 99_999_999L, vm.uiState.value.totalAmount)
        assertEquals(listOf(99_999_999L to 200), vm.uiState.value.groupedEnvelopes)
    }

    @Test fun tc24_resetClearsLimitState() = runTest(dispatcher) {
        val vm = readyViewModel()
        vm.typeKeys("9".repeat(12))
        vm.resetData()
        advanceUntilIdle()
        assertEquals("", vm.uiState.value.rawDigits)
        assertEquals(0, vm.uiState.value.amountLimitTrigger)
    }
}
