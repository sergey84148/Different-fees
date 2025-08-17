package ru.netology

import java.io.IO.println

enum class CardType { MASTERCARD, VISA, MIR }

data class TransferResult(
    val success: Boolean,
    val message: String?,
    val totalAmountWithCommission: Double?
)

fun calculateTransfer(cardType: CardType = CardType.MIR, previousTransfersInMonth: Double = 0.0, transferAmount: Double): TransferResult {
    // Проверяем лимиты на максимальную сумму перевода
    if (transferAmount > 150_000 || previousTransfersInMonth + transferAmount > 600_000) {
        return TransferResult(false, "Превышен дневной/месячный лимит.", null)
    }

    var commission = 0.0
    var amountToSend = transferAmount

    when (cardType) {
        CardType.MASTERCARD -> {
            val threshold = 75_000.0

            if (previousTransfersInMonth >= threshold) {
                // Предыдущие переводы уже превышают порог, берем комиссию сразу
                commission = transferAmount * 0.006 + 20
            } else {
                val remainingThreshold = threshold - previousTransfersInMonth

                if (remainingThreshold >= transferAmount) {
                    // Платеж укладывается в оставшийся льготный остаток
                    commission = 0.0
                } else {
                    // Часть суммы превышает порог
                    val overLimitAmount = transferAmount - remainingThreshold
                    commission = overLimitAmount * 0.006 + 20
                }
            }
        }

        CardType.VISA -> {
            commission = transferAmount * 0.0075
            if (commission < 35) {
                commission = 35.0
            }
        }

        CardType.MIR -> {
            commission = 0.0
        }
    }

    amountToSend += commission

    return TransferResult(true, null, amountToSend)
}

// Примеры использования функции
fun main() {
    val result1 = calculateTransfer(CardType.MASTERCARD, 0.0, 50_000.0)
    println(result1) // Успех, комиссия 0

    val result2 = calculateTransfer(CardType.VISA, 0.0, 10_000.0)
    println(result2) // Успех, комиссия минимум 35 рублей

    val result3 = calculateTransfer(CardType.MASTERCARD, 80_000.0, 100_000.0)
    println(result3) // Ошибка, превышен месячный лимит

    val result4 = calculateTransfer(CardType.MASTERCARD, 70_000.0, 10_000.0)
    println(result4) // Оплата полной суммы без комиссии

    val result5 = calculateTransfer(CardType.MASTERCARD, 70_000.0, 15_000.0)
    println(result5) // Условие: лимит превышен на 5 тыс., считается комиссия только с 5 тыс.
}